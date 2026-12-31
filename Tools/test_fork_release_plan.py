"""Regression tests for automatic release planning (no credentials or network)."""
import unittest
from pathlib import Path

from fork_release_plan import select_version


class ForkReleasePlanTests(unittest.TestCase):
    def test_notes_trigger_next_patch_not_previous_release(self):
        self.assertEqual(select_version("12.1.7", "auto", "", {"12.1.7"}, {"12.1.7", "12.1.8"}), "12.1.8")

    def test_notes_trigger_actual_next_minor_or_major(self):
        self.assertEqual(select_version("12.1.34", "auto", "", {"12.1.34"}, {"12.1.34", "12.2.0"}), "12.2.0")
        self.assertEqual(select_version("12.2.9", "auto", "", {"12.2.9"}, {"13.0.0"}), "13.0.0")

    def test_ambiguous_next_semantic_versions_fail_closed(self):
        with self.assertRaisesRegex(ValueError, "Ambiguous"):
            select_version("12.1.34", "auto", "", {"12.1.34"}, {"12.1.35", "12.2.0"})
        self.assertEqual(select_version("12.1.34", "minor", "", {"12.1.34"}, {"12.1.35", "12.2.0"}), "12.2.0")

    def test_auto_only_retries_current_unpublished_version(self):
        self.assertEqual(select_version("12.2.0", "auto", "", {"12.1.34"}, {"12.2.0", "12.2.1"}), "12.2.0")
        self.assertEqual(select_version("12.1.34", "auto", "", {"12.1.34"}, {"12.3.0"}), "")

    def test_no_notes_is_a_noop(self):
        self.assertEqual(select_version("12.1.7", "auto", "", {"12.1.7"}, {"12.1.7"}), "")

    def test_retry_unpublished_version(self):
        self.assertEqual(select_version("12.1.8", "auto", "", {"12.1.7"}, {"12.1.8"}), "12.1.8")

    def test_explicit_existing_version_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "already published"):
            select_version("12.1.7", "none", "", {"12.1.7"}, {"12.1.7"})

    def test_explicit_missing_notes_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "Missing"):
            select_version("12.1.7", "patch", "", {"12.1.7"}, set())

    def test_downgrade_and_invalid_version_rejected(self):
        for version in ["12.1.6", "12.01.8", "12.1.8-staging", "12.1.8; echo nope"]:
            with self.subTest(version=version), self.assertRaises(ValueError):
                select_version("12.1.7", "patch", version, set(), {version})

    def test_semver_numeric_counters_and_explicit_minor(self):
        self.assertEqual(select_version("12.1.9", "auto", "", {"12.1.9"}, {"12.1.10"}), "12.1.10")
        self.assertEqual(select_version("12.1.9", "minor", "", {"12.1.9"}, {"12.2.0"}), "12.2.0")

    def test_unknown_bump_rejected(self):
        with self.assertRaisesRegex(ValueError, "Unknown"):
            select_version("12.1.7", "other", "", set(), set())

    def test_source_behind_published_version_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "precede"):
            select_version("12.1.6", "auto", "", {"12.1.7"}, {"12.1.6"})


class ForkReleaseWorkflowTests(unittest.TestCase):
    def test_release_is_immutable_and_apple_is_independent(self):
        root = Path(__file__).resolve().parents[1]
        release = (root / ".github/workflows/fork-release.yml").read_text()
        apple = (root / ".github/workflows/fork-apple-release.yml").read_text()
        self.assertNotIn("--clobber", release)
        self.assertNotIn("--clobber", apple)
        self.assertNotIn("runs-on: macos-", release)
        self.assertIn("needs: [bump, android]", release)
        self.assertIn("needs: [bump, publish]", release)
        self.assertIn("cancel-in-progress: true", apple)
        self.assertIn("gh workflow run fork-apple-release.yml", release)
        self.assertIn("testFullDebugUnitTest", release)
        self.assertIn("4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab", release)
        self.assertIn("assembleFullRelease -PstagingRelease", release)
        self.assertIn("sha256sum -c -", release)
        self.assertIn("Tools/i18n_audit.py --ci HEAD", release)
        self.assertIn("gh release edit", release)
