# Security policy

## Reporting a vulnerability

Please do **not** open a public issue for security problems. Use GitHub’s
private vulnerability reporting for this repository (Security tab → Report a
vulnerability) once the repository is public. Include:

- Affected version and Android version/device
- Steps to reproduce and expected vs. actual behavior
- Impact assessment and any suggested fix

You should receive an acknowledgement before any public disclosure is
coordinated. Please allow reasonable time for a fix and a signed release.

## Scope notes

- Never include keystores, passwords, tokens, or personal data in reports.
- Signing keys are never stored in this repository; a report claiming
  otherwise should itself be treated as sensitive and reported privately.
- Streaming depends on an upstream service; availability changes there are
  not security vulnerabilities in this app, but credential or data exposure
  would be.

## About the embedded InnerTube client key

Secret scanners may flag an `AIza...` literal in the InnerTube module and
the PoToken flow. This is the public YouTube/InnerTube **client key**
inherited from upstream (Blazify/Metrolist/InnerTune): the same value is
embedded in YouTube Music's own web pages and shared by every user of
these clients. It is not a project credential, is not registered to or
billed to this project, and cannot be restricted or rotated by us.
Personal authentication uses the user's own login cookies, which are
never stored in this repository. A narrow scanner allowlist
(`.gitleaks.toml`) covers exactly these inherited literals. See
`docs/API_KEY_AUDIT.md` for the full audit.
