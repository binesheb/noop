"""Select a new immutable fork release from checked-in notes; no GitHub writes."""
import json
import re
import sys
from pathlib import Path

VERSION = re.compile(r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\Z")


def parts(version):
    if not VERSION.fullmatch(version):
        raise ValueError(f"Invalid stable SemVer: {version!r}")
    return tuple(map(int, version.split(".")))


def select_version(current, mode, override, published, notes):
    major, minor, patch = parts(current)
    if mode not in {"auto", "patch", "minor", "major", "none"}:
        raise ValueError(f"Unknown bump: {mode!r}")
    if override:
        target = override
    elif mode == "auto":
        if current not in published:
            target = current
        else:
            candidates = {
                f"{major}.{minor}.{patch + 1}",
                f"{major}.{minor + 1}.0",
                f"{major + 1}.0.0",
            } & notes
            if len(candidates) > 1:
                raise ValueError("Ambiguous next release notes; select exactly one semantic version")
            if not candidates:
                return ""
            target = candidates.pop()
    else:
        target = {
            "patch": f"{major}.{minor}.{patch + 1}",
            "minor": f"{major}.{minor + 1}.0",
            "major": f"{major + 1}.0.0",
            "none": current,
        }[mode]
    if parts(target) < parts(current):
        raise ValueError("Release version cannot move backwards")
    if target in published:
        raise ValueError(f"v{target} is already published; never rebuild or replace its APK")
    if any(parts(target) < parts(v) for v in published if VERSION.fullmatch(v)):
        raise ValueError("Release version cannot precede a published version")
    if target not in notes:
        if mode == "auto" and not override:
            return ""
        raise ValueError(f"Missing docs/releases/v{target}.md")
    return target


def main():
    current, mode, override, releases_path = sys.argv[1:]
    releases = json.loads(Path(releases_path).read_text())
    published = {
        release["tagName"][1:] for release in releases
        if not release["isDraft"] and not release["isPrerelease"]
        and release["tagName"].startswith("v")
    }
    notes = {path.stem[1:] for path in Path("docs/releases").glob("v*.md")}
    print(select_version(current, mode, override, published, notes))


if __name__ == "__main__":
    main()
