# Security policy

TenSeven Terminal is an SSH client, so it handles keys and passwords. Report a vulnerability privately through
GitHub's "Report a vulnerability" button on the Security tab. Do not open a public issue. Expect a first reply within
a week.

- Only the latest release is supported.
- Releases are signed with the same TenSeven key as the other TenSeven apps and published on GitHub only.
  Check the `SHA256SUMS` file shipped with each release.
- The app is a fork of [ConnectBot](https://github.com/connectbot/connectbot). Problems in ConnectBot or in its
  libraries (sshlib, termlib) are also worth reporting upstream.
