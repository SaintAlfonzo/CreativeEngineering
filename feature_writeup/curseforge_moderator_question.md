# Question for CurseForge moderators (draft 2026-12-28, not sent)

**Subject:** Quick check before I submit: AutoModpack fork and installer pack

Hi! I run a modded server and want to make joining it easy. Before I submit anything, is this OK?

- A fork of AutoModpack (LGPL-3.0, fully credited) that only installs updates I've signed.
- A small modpack containing just that mod, as my server's installer.

The mod has no server address built in. Players type in mine and approve the install. Whatever is on CurseForge or
Modrinth downloads from there; the rest, like my unfinished mods, comes from my server.

I know the safety policy says jars can be downloaded "only from the CurseForge or Modrinth API" and that addresses
loaded at runtime "are not allowed." Read strictly, that would also rule out AutoModpack, which is already on
CurseForge. I'm hoping the point is to stop code players didn't choose, and here they choose the server themselves. Is
that a fair reading? If not, what would I need to change?

The pack is small on purpose. As I publish my mods here, it'll grow into a full modpack.

Thanks for your time!

## Notes for replies

- **"Low effort":** the pack exists so players can install in one step and see the right page; it adds signed updates
  that the original mod does not have. It will grow into the full pack; I can hold it until then.
- **Full publishing:** my mods and forks become their own projects (license permitting, credited), third-party mods
  come from the manifest, and the server delivery shrinks or goes.
- **Do not claim** the signature check exists until it is built, or that nothing downloads without a prompt for stock
  AutoModpack settings; the prompt on update depends on `update-selected-modpack-on-launch = false`.
