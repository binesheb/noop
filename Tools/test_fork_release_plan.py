"""Regression tests for automatic release planning (no credentials or network)."""
import unittest

from fork_release_plan import select_version


class ForkReleasePlanTests(unittest.TestCase):
    def test_notes_trigger_next_patch_not_previous_release(self):
        self.assertEqual(select_version("12.1.7", "auto", "", {"12.1.7"}, {"12.1.7", "12.1.8"}), "12.1.8")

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
