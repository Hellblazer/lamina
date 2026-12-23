export const meta = {
  name: 'corpus-catalog-pipeline',
  description: 'Fixed pipeline per paper: read (segments for long documents), page audit, prose audit, independent verification, with a script gate after each stage',
  phases: [
    { title: 'Read', detail: 'whole paper, or one segment of a long document with every page viewed' },
    { title: 'Segment check', detail: 'second agent checks each segment note against its pages' },
    { title: 'Merge', detail: 'master note for a long document' },
    { title: 'Page audit', detail: 'every equation, value and absence claim on the page image' },
    { title: 'Second transcription', detail: 'independent transcription of every equation from the page, reconciled with the note' },
    { title: 'Prose audit', detail: 'every sentence against the full text' },
    { title: 'Verify', detail: 'independent, paper first, twenty claims, five on page images' },
    { title: 'Gate', detail: 'script checks; an agent only runs the script and returns its output' },
  ],
}
// args: { C: corpus dir, G: path of gate.py, short: [tumbler], long: { tumbler: segments } }
const C = args.C, G = args.G
const pad = n => String(n).padStart(2, '0')
const gateCmd = (stage, t, seg) => `python3 -I "${G}" "${C}" ${stage} ${t}${seg ? ' ' + seg : ''}`
const selfGate = (stage, t, seg) => `

Before you return, run this check and fix everything it lists, then run it again until "pass" is true:
  ${gateCmd(stage, t, seg)}
If an item cannot be fixed because the paper itself lacks the thing (for example it has no equations where the script expects rows), say so in the note's Uncertain section and in your reply; do not invent content to satisfy the check.`

const GATE = { type: 'object', properties: { pass: { type: 'boolean' }, failures: { type: 'array', items: { type: 'string' } } }, required: ['pass', 'failures'] }
const DONE = { type: 'object', properties: { done: { type: 'boolean' }, gate_pass: { type: 'boolean' }, remarks: { type: 'string' } }, required: ['done', 'gate_pass', 'remarks'] }

const gate = (stage, t, seg) => agent(
  `Run exactly this command and nothing else, then return the "pass" and "failures" fields of the JSON it prints, unchanged. Do not read or edit any file, and do not fix anything.\n\n  ${gateCmd(stage, t, seg)}`,
  { label: `gate:${stage}:${t}${seg ? '/' + seg : ''}`, phase: 'Gate', schema: GATE, model: 'haiku', effort: 'low' })

// Run a stage, gate it by script, retry once with the failure list, then give up on the paper at that stage.
async function staged(stage, t, seg, phase, prompt) {
  await agent(prompt + selfGate(stage, t, seg), { label: `${stage}:${t}${seg ? '/' + seg : ''}`, phase, schema: DONE })
  let g = await gate(stage, t, seg)
  if (g && g.pass) return { ok: true, tries: 1 }
  const fails = g ? g.failures : ['the gate did not run']
  await agent(prompt + `\n\nThis stage was already attempted and the check failed with:\n- ${fails.join('\n- ')}\nRepair the existing output; do not start again from nothing.` + selfGate(stage, t, seg),
    { label: `${stage}:${t}${seg ? '/' + seg : ''}:retry`, phase, schema: DONE })
  g = await gate(stage, t, seg)
  return { ok: !!(g && g.pass), tries: 2, failures: g ? g.failures : ['the gate did not run'] }
}

const pRead = t => `Follow the brief at ${C}/READER.md exactly; read it first, in full. Your batch is one paper: its manifest is ${C}/manifest/${t}.json (\`text\` is the complete extracted text, \`pagetext\` the page-marked text layer, \`note\` where the note goes, \`counts_from_text\` a check on your equation and figure counts). Do not open the \`pdf\` path. Write the note, then the result file at ${C}/results/read-${t}.json as the brief's "Result file" section says, with "batch": "${t}".`
const pSeg = (t, s) => `Follow the brief at ${C}/SEGMENT.md exactly; read it first, in full. Your segment manifest: ${C}/segments/${t}/seg-${pad(s)}.json. Write your note at its \`segnote\` path and your result file at its \`result\` path.`
const pSegCheck = (t, s) => `Independent check of a segment note for a long document. You did not write it.

Segment manifest: ${C}/segments/${t}/seg-${pad(s)}.json. It gives \`pdf\` (read-only; inside a DEVONthink database folder: never write, move, rename or delete anything there), \`first_page\`, \`last_page\`, \`segment_text\`, \`imgdir\` and \`segnote\` (the note under test).

1. Read \`segment_text\` in full first, then the note.
2. Completeness: count the numbered or displayed equations on the segment's pages yourself (render any page whose text layer is unclear: pdftoppm -r 200 -f N -l N -png "<pdf>" "<imgdir>/sv"). Every one must have a row. Do the same for parameter tables, figures and printed section headings. Add what is missing, transcribing equations from the page image.
3. Accuracy: check at least fifteen items against the page image, chosen across the whole page range: eight equation rows (every term, sign, index and summation range), four parameter values, three figure or simulation descriptions. Correct what is wrong.
4. Append a section "## Segment check" to the note: what you counted, what you added, what you corrected (old to new). Add nothing from outside the document.`
const pMerge = t => `Follow the brief at ${C}/MERGE.md exactly; read it first, in full, and read ${C}/READER.md for the note format. Manifest: ${C}/manifest/${t}.json (\`note\`, \`text\`, \`pdf\`, \`imgdir\`). segdir: ${C}/segnotes/${t}. result: ${C}/results/merge-${t}.json. Merged page logs keep the form "page_view: PDF p. N — ...", one line per page.`
const pPages = t => `Follow the brief at ${C}/EQAUDIT.md exactly; read it first, in full. Manifest for your paper: ${C}/manifest/${t}.json (\`groundtruth\` is empty when there is none). Create \`imgdir\` with mkdir -p if needed. Edit nothing but the note and your image folder. Write your result file at ${C}/results/auditA-${t}.json.`
const pDouble = t => `Follow the brief at ${C}/EQDOUBLE.md exactly; read it first, in full. Manifest for your paper: ${C}/manifest/${t}.json. eq2: ${C}/eq2/${t}.md. result: ${C}/results/double-${t}.json. Edit nothing but the note, your eq2 file and your image folder.`
const pProse = t => `Follow the brief at ${C}/PROSEAUDIT.md exactly; read it first, in full. Manifest for your paper: ${C}/manifest/${t}.json (earlier verifiers' reports named there may not exist; skip them if so). Edit nothing but the note. Write your result file at ${C}/results/auditB-${t}.json.`
const pVerify = t => `Follow the brief at ${C}/VERIFY2.md exactly, with two changes: your report goes at ${C}/verify/${t}.md (where the brief says \`verify2\`), and your result file at ${C}/results/ver-${t}.json. Read the brief first, in full. Manifest for your paper: ${C}/manifest/${t}.json. Do not read anything under ${C}/results/, ${C}/codex/ or ${C}/groundtruth/, and do not treat the note's "Audit A", "Audit B", "Segment check" or "Page views" sections as evidence or as claims to sample: your check is independent of earlier checkers. Sample from the content sections.`

async function tail(t, from) {
  const out = {}
  for (const [stage, phase, p] of [['pages', 'Page audit', pPages], ['double', 'Second transcription', pDouble], ['prose', 'Prose audit', pProse], ['verify', 'Verify', pVerify]]) {
    out[stage] = await staged(stage, t, null, phase, p(t))
    if (!out[stage].ok) return { ...from, ...out, failedAt: stage }
  }
  return { ...from, ...out, failedAt: null }
}

const shortRun = pipeline(args.short, async t => {
  const read = await staged('read', t, null, 'Read', pRead(t))
  if (!read.ok) return { t, read, failedAt: 'read' }
  return tail(t, { t, read })
})
const longDocs = Object.keys(args.long)
const longRun = pipeline(longDocs, async t => {
  const segs = await parallel(Array.from({ length: args.long[t] }, (_, i) => async () => {
    const r = await staged('segment', t, i + 1, 'Read', pSeg(t, i + 1))
    if (!r.ok) return r
    await agent(pSegCheck(t, i + 1), { label: `segcheck:${t}/${i + 1}`, phase: 'Segment check', schema: DONE })
    const g = await gate('segment', t, i + 1)
    return { ok: !!(g && g.pass), tries: r.tries, failures: g ? g.failures : ['the gate did not run'] }
  }))
  if (segs.some(s => !s || !s.ok)) return { t, segs, failedAt: 'segment' }
  const merge = await staged('merge', t, null, 'Merge', pMerge(t))
  if (!merge.ok) return { t, segs, merge, failedAt: 'merge' }
  return tail(t, { t, segs, merge })
})
const [S, L] = await Promise.all([shortRun, longRun])
const all = [...S.map((r, i) => r || { t: args.short[i], failedAt: 'crashed' }), ...L.map((r, i) => r || { t: longDocs[i], failedAt: 'crashed' })]
const retried = all.filter(r => ['read', 'merge', 'pages', 'double', 'prose', 'verify'].some(k => r[k] && r[k].tries > 1) || (r.segs || []).some(s => s && s.tries > 1)).map(r => r.t)
return {
  papers: all.length,
  passed: all.filter(r => r.failedAt === null).map(r => r.t).length,
  failed: all.filter(r => r.failedAt !== null).map(r => ({ t: r.t, at: r.failedAt, why: (r[r.failedAt] && r[r.failedAt].failures) || (r.segs || []).filter(s => s && !s.ok).flatMap(s => s.failures || []) })),
  retried,
}
