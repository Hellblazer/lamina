# Lamina Pages

The landing page and guides are HTML in `docs-site/web/`. The shared header and footer live in
`theme/guide.html`. The styles adapt the [Nexus site](https://github.com/Hellblazer/nexus/tree/13afd63659/web)
under AGPL-3.0-or-later. The cortical illustration is generated artwork, separate from the scientific diagrams.

`repo_links.py` adds the guides to the MkDocs build and search index. It reads the CL6 and CL7 samples
directly from the eight committed cARTWORD probe tables. The browser switches between stored traces.
It never runs the model. The library overview comes from the root README, and the scoreboard comes
from `docs/README.md`. Links to source and run files open on GitHub.

## Preview

Run these commands at the repository root with a Python virtual environment active.

```sh
python -m pip install 'mkdocs==1.6.1' 'mkdocs-material==9.8.2'
mkdocs build --strict
python docs-site/check_site.py target/site
mkdocs serve
```

Open the local address printed by MkDocs. Check both readings on the homepage, switch the final
sound from 3 to 5, and use the time slider. For the Java comparison follow the getting started
guide. The Pages workflow checks the build and local links before deploying from `develop`.
