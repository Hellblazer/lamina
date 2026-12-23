// SPDX-License-Identifier: AGPL-3.0-or-later
const traces = JSON.parse(document.getElementById('records').textContent)
const panel = document.getElementById('trace')
const plot = document.getElementById('plot')
const axes = document.getElementById('axes')
const slider = document.getElementById('time')
const link = document.getElementById('record')
const cursor = document.getElementById('cursor')
let samples
let width
const x = ms => 40 + ms / 600 * (width - 60)
const y = value => 108 - value * 125

function readTime() {
  const ms = Number(slider.value)
  cursor.setAttribute('transform', 'translate(' + x(ms) + ' 0)')
  const [a, b] = samples[ms]
  cursor.querySelector('circle').setAttribute('cy', y(a))
  cursor.querySelector('circle:last-child').setAttribute('cy', y(b))
  document.getElementById('sample').value = ms + ' ms'
  document.getElementById('reading').textContent =
    'At ' + ms + ' ms, 1–2–3 is at ' + a.toFixed(6) + ' and 1–4–5 is at ' + b.toFixed(6) + '.'
}

function draw() {
  width = Math.max(180, plot.clientWidth)
  plot.setAttribute('viewBox', '0 0 ' + width + ' 240')
  axes.replaceChildren()
  function element(tag, attributes, text = '') {
    const node = document.createElementNS('http://www.w3.org/2000/svg', tag)
    for (const [key, value] of Object.entries(attributes)) node.setAttribute(key, value)
    node.textContent = text
    axes.append(node)
  }
  for (const ms of [0, 50, 100]) {
    element('rect', {x:x(ms), y:8, width:x(ms + 50) - x(ms) - 1, height:197, fill:'var(--blue-soft)'})
  }
  for (const v of [-0.6, -0.3, 0, 0.3, 0.6]) {
    element('line', {x1:x(0), x2:x(600), y1:y(v), y2:y(v), class:v === 0 ? 'zero' : ''})
    element('text', {x:30, y:y(v)+4, 'text-anchor':'end'}, v)
  }
  for (let ms = 0; ms <= 600; ms += width < 400 ? 150 : 100) {
    element('text', {x:x(ms), y:228, 'text-anchor':'middle'}, ms)
  }
  plot.querySelectorAll('path').forEach((line, i) => {
    line.setAttribute('d', 'M' + samples.map((pair, ms) => x(ms) + ',' + y(pair[i])).join('L'))
  })
  readTime()
}

function selectTrace() {
  const figure = panel.querySelector('[data-figure][aria-pressed="true"]').dataset.figure
  const folder = panel.querySelector('[data-folder][aria-pressed="true"]').dataset.folder
  const source = folder + 'fig' + figure + '_trace.tsv'
  samples = traces[source]
  link.href = 'https://github.com/Hellblazer/lamina/blob/develop/docs/cartword/probe/out/' + source
  link.textContent = 'Figure ' + figure + ' probe table (' + (folder ? 'printed' : 'reading A') + ')'
  draw()
}

for (const button of panel.querySelectorAll('.choose button')) {
  button.addEventListener('click', () => {
    button.parentElement.querySelector('[aria-pressed="true"]').setAttribute('aria-pressed', 'false')
    button.setAttribute('aria-pressed', 'true')
    selectTrace()
  })
}
function point(event) {
  const local = event.clientX - plot.getBoundingClientRect().left
  slider.value = Math.round((local - x(0)) * 600 / (x(600) - x(0)))
  readTime()
}
plot.addEventListener('pointerdown', point)
plot.addEventListener('pointermove', event => { if (event.buttons === 1) point(event) })
slider.addEventListener('input', readTime)
panel.hidden = false
selectTrace()
new ResizeObserver(draw).observe(plot)
