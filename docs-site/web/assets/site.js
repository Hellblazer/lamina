// SPDX-License-Identifier: AGPL-3.0-or-later
// Preserve links into the README from before the guides became the homepage.
const oldSections = ['what-it-does', 'the-circuit', 'packages', 'performance-simd-and-gpu',
  'using-it', 'how-the-models-are-checked', 'design-records', 'provenance', 'license']
function followLink() {
  const id = location.hash.slice(1)
  if (document.querySelector('.intro') && oldSections.includes(id)) {
    location.replace('overview/#' + id)
  }
  const target = document.getElementById(id)
  if (target instanceof HTMLDetailsElement) target.open = true
}
window.addEventListener('hashchange', followLink)
followLink()

const contents = document.querySelector('.contents')
if (contents) {
  contents.hidden = false
  contents.addEventListener('click', () => {
    contents.setAttribute('aria-expanded', String(contents.getAttribute('aria-expanded') !== 'true'))
  })
}

for (const pre of document.querySelectorAll('.cmd pre')) {
  const button = document.createElement('button')
  button.className = 'copy'
  button.textContent = 'Copy'
  button.setAttribute('aria-live', 'polite')
  pre.after(button)
  let reset
  button.addEventListener('click', async () => {
    try {
      await navigator.clipboard.writeText(pre.textContent.trim())
      button.textContent = 'Copied'
    } catch {
      window.getSelection().selectAllChildren(pre)
      button.textContent = 'Copy selection'
    }
    clearTimeout(reset)
    reset = setTimeout(() => { button.textContent = 'Copy' }, 2000)
  })
}
