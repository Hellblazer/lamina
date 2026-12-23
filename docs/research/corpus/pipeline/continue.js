export const meta = {
  name: 'corpus-catalog-wave2-continue',
  description: 'Finish wave 2 from where the first run stopped: remaining stages per paper; gates are run by script afterwards',
  phases: [
    { title: 'Merge' }, { title: 'Page audit' }, { title: 'Second transcription' }, { title: 'Prose audit' }, { title: 'Verify' },
  ],
}
const C = args.C, G = args.G
const DONE = { type: 'object', properties: { done: { type: 'boolean' }, gate_pass: { type: 'boolean' }, remarks: { type: 'string' } }, required: ['done', 'gate_pass', 'remarks'] }
const selfGate = (stage, t) => `

Before you return, run this check and fix everything it lists, then run it again until "pass" is true:
  python3 -I "${G}" "${C}" ${stage} ${t}
If an item cannot be fixed because the paper itself lacks the thing, say so in the note's Uncertain section and in your reply; do not invent content to satisfy the check.`
const P = {
  merge: t => `Follow the brief at ${C}/MERGE.md exactly; read it first, in full, and read ${C}/READER.md for the note format. Manifest: ${C}/manifest/${t}.json (\`note\`, \`text\`, \`pdf\`, \`imgdir\`). segdir: ${C}/segnotes/${t}. result: ${C}/results/merge-${t}.json. Merged page logs keep the form "page_view: PDF p. N — ...", one line per page.`,
  pages: t => `Follow the brief at ${C}/EQAUDIT.md exactly; read it first, in full. Manifest for your paper: ${C}/manifest/${t}.json (\`groundtruth\` is empty when there is none). Create \`imgdir\` with mkdir -p if needed. Edit nothing but the note and your image folder. Write your result file at ${C}/results/auditA-${t}.json.`,
  double: t => `Follow the brief at ${C}/EQDOUBLE.md exactly; read it first, in full. Manifest for your paper: ${C}/manifest/${t}.json. eq2: ${C}/eq2/${t}.md. result: ${C}/results/double-${t}.json. Edit nothing but the note, your eq2 file and your image folder.`,
  prose: t => `Follow the brief at ${C}/PROSEAUDIT.md exactly; read it first, in full. Manifest for your paper: ${C}/manifest/${t}.json (earlier verifiers' reports named there may not exist; skip them if so). Edit nothing but the note. Write your result file at ${C}/results/auditB-${t}.json.`,
  verify: t => `Follow the brief at ${C}/VERIFY2.md exactly, with two changes: your report goes at ${C}/verify/${t}.md (where the brief says \`verify2\`), and your result file at ${C}/results/ver-${t}.json. Read the brief first, in full. Manifest for your paper: ${C}/manifest/${t}.json. Do not read anything under ${C}/results/, ${C}/eq2/, ${C}/codex/ or ${C}/groundtruth/, and do not treat the note's "Audit A", "Audit B", "Equation reconciliation", "Segment check" or "Page views" sections as evidence or as claims to sample: your check is independent of earlier checkers. Sample from the content sections.`,
}
const PH = { merge: 'Merge', pages: 'Page audit', double: 'Second transcription', prose: 'Prose audit', verify: 'Verify' }
const ORDER = ['merge', 'pages', 'double', 'prose', 'verify']
const pad = n => String(n).padStart(2, '0')
const pSegCheck = (t, s) => `Independent check of a segment note for a long document. You did not write it.

Segment manifest: ${C}/segments/${t}/seg-${pad(s)}.json. It gives \`pdf\` (read-only; inside a DEVONthink database folder: never write, move, rename or delete anything there), \`first_page\`, \`last_page\`, \`segment_text\`, \`imgdir\` and \`segnote\` (the note under test).

1. Read \`segment_text\` in full first, then the note.
2. Completeness: count the numbered or displayed equations on the segment's pages yourself (render any page whose text layer is unclear: pdftoppm -r 200 -f N -l N -png "<pdf>" "<imgdir>/sv"). Every one must have a row. Do the same for parameter tables, figures and printed section headings. Add what is missing, transcribing equations from the page image.
3. Accuracy: check at least fifteen items against the page image, chosen across the whole page range: eight equation rows (every term, sign, index and summation range), four parameter values, three figure or simulation descriptions. Correct what is wrong.
4. Append a section "## Segment check" to the note: what you counted, what you added, what you corrected (old to new). Add nothing from outside the document.`
const items = Object.keys(args.from)
const out = await pipeline(items, async t => {
  const done = []
  for (const sg of ((args.segcheck || {})[t] || [])) {
    const r = await agent(pSegCheck(t, sg), { label: 'segcheck:' + t + '/' + sg, phase: 'Merge', schema: DONE })
    done.push({ s: 'segcheck' + sg, ok: !!r, gate: r ? r.gate_pass : null })
  }
  for (const s of ORDER.slice(ORDER.indexOf(args.from[t]))) {
    const r = await agent(P[s](t) + selfGate(s, t), { label: s + ':' + t, phase: PH[s], schema: DONE })
    done.push({ s, ok: !!r, gate: r ? r.gate_pass : null })
    if (!r) break
  }
  return done
})
return { papers: items.length, incomplete: items.filter((t, i) => !out[i] || out[i].some(x => !x.ok)), selfGateFalse: items.filter((t, i) => out[i] && out[i].some(x => x.gate === false)) }