# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Iteration boundaries and attributable-event filename correspondence."""
import importlib.util
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))
spec = importlib.util.spec_from_file_location("architecture_review_evidence", SCRIPTS / "architecture_review_evidence.py")
evidence = importlib.util.module_from_spec(spec)
spec.loader.exec_module(evidence)


class ArchitectureReviewEvidenceTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.design = self.root / "enterprise-architecture/design"
        hcrl = self.design / "review/9.8.7/hcrl-9.8.7-004.pending.md"
        hcrl.parent.mkdir(parents=True)
        hcrl.write_text("Pending semantic record\n")
        self.release = self.design / "evidence/9.8.7"
        self.boundary = self.release / "004"

    def record(self, role, name, event):
        side, label = evidence.ROLES[role]
        path = self.boundary / side / role / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(f"**{label}: {event}.**\nAttributable source: fixture, not a real historical event.\n")
        return path

    def pair(self):
        task = self.record("ai-agent-tasks", "20261021T064322Z-review.md", "2026-10-21T17:43:22.583+11:00")
        report = self.record("ai-agent-reports", "20261021T070000Z-review.md", "2026-10-21T07:00:00.123456Z")
        return task, report

    def check(self):
        return evidence.check_iteration(self.root, "9.8.7", "004")

    def test_offset_fraction_and_multiple_tasks_reports_use_one_model_without_mutation(self):
        self.pair()
        self.record("ai-agent-tasks", "20261021T064400Z-application.md", "2026-10-21T06:44:00Z")
        before = {p: p.read_bytes() for p in self.root.rglob("*") if p.is_file()}
        result = self.check()
        self.assertEqual("PASS", result["outcome"])
        self.assertEqual(3, len(result["records"]))
        self.assertEqual(before, {p: p.read_bytes() for p in self.root.rglob("*") if p.is_file()})

    def test_release_level_before_after_are_rejected(self):
        self.pair()
        (self.release / "before").mkdir()
        with self.assertRaisesRegex(ValueError, "requires an HCRL iteration"):
            self.check()

    def test_wrong_role_or_intermediate_provenance_taxonomy_is_rejected(self):
        task, _ = self.pair()
        wrong = self.boundary / "after/review/ai-agent-tasks"
        wrong.mkdir(parents=True)
        task.rename(wrong / task.name)
        self.assertEqual("FAIL", self.check()["outcome"])

    def test_output_at_iteration_root_is_rejected(self):
        self.pair()
        (self.boundary / "mapping.csv").write_text("durable output\n")
        self.assertEqual("FAIL", self.check()["outcome"])

    def test_supporting_evidence_needs_no_universal_metadata_or_archive(self):
        self.pair()
        (self.boundary / "after/mapping.csv").write_text("source,destination\na,b\n")
        self.assertEqual("PASS", self.check()["outcome"])

    def test_recorded_time_and_filename_must_correspond(self):
        task, _ = self.pair()
        task.rename(task.with_name("20261021T064323Z-review.md"))
        self.assertEqual("FAIL", self.check()["outcome"])

    def test_missing_or_invalid_event_or_offset_is_rejected(self):
        task, _ = self.pair()
        for body in ("No event field", "Task-Issued-At: 2026-10-21T06:43:22",
                     "Task-Issued-At: 2026-02-31T06:43:22Z"):
            with self.subTest(body=body):
                task.write_text(body)
                self.assertEqual("FAIL", self.check()["outcome"])

    def test_unavailable_original_time_remains_unresolved_without_fabricated_prefix(self):
        _, report = self.pair()
        report.write_text("Report-Produced-At: UNRESOLVED\nKnown original source unavailable.\n")
        report.rename(report.with_name("UNRESOLVED-review.md"))
        self.assertEqual("UNRESOLVED", self.check()["outcome"])

    def test_task_without_report_is_unresolved_not_a_completion_claim(self):
        _, report = self.pair()
        report.unlink()
        self.assertEqual("UNRESOLVED", self.check()["outcome"])

    def test_other_iterations_and_historical_layout_are_not_rewritten_or_audited(self):
        self.pair()
        old = self.design / "evidence/1.1.3/before/original.txt"
        old.parent.mkdir(parents=True)
        old.write_text("historical layout\n")
        prior = self.release / "003/after/ai-agent-reports/original.md"
        prior.parent.mkdir(parents=True)
        prior.write_text("historical original, no manufactured time\n")
        self.assertEqual("PASS", self.check()["outcome"])
        self.assertEqual("historical original, no manufactured time\n", prior.read_text())

    def test_no_unnecessary_empty_evidence_package_is_required(self):
        self.assertEqual("PASS", self.check()["outcome"])
        self.assertFalse(self.boundary.exists())

    def test_selected_hcrl_version_and_iteration_must_be_identifiable(self):
        with self.assertRaisesRegex(ValueError, "No corresponding HCRL"):
            evidence.check_iteration(self.root, "9.8.7", "005")
        with self.assertRaises(ValueError):
            evidence.check_iteration(self.root, "9.8.7/other", "004")
        with self.assertRaises(ValueError):
            evidence.check_iteration(self.root, "9.8.7", "../004")

    def test_emission_preserves_supplied_task_event_and_captures_report_write_event(self):
        task = evidence.emit_record(self.root, '9.8.7', '004', 'ai-agent-tasks', 'explicit-task',
            'Operative instruction', event='2026-10-21T17:43:22.583+11:00', source='Synthetic instruction event')
        self.assertEqual(task.name, '20261021T064322Z-explicit-task.md')
        report = evidence.emit_record(self.root, '9.8.7', '004', 'ai-agent-reports', 'explicit-report', 'Outcome facts')
        self.assertIsNone(evidence.check_event(report, 'Report-Produced-At'))
        self.assertIn('completed initial Report emission', report.read_text())
        unresolved = evidence.emit_record(self.root, '9.8.7', '004', 'ai-agent-tasks', 'unknown-event', 'Instruction')
        self.assertEqual(unresolved.name, 'unresolved-unknown-event.md')
        self.assertIsNotNone(evidence.check_event(unresolved, 'Task-Issued-At'))
        with self.assertRaises(FileExistsError):
            evidence.emit_record(self.root, '9.8.7', '004', 'ai-agent-tasks', 'explicit-task',
                'Changed instruction', event='2026-10-21T17:43:22.583+11:00', source='Synthetic instruction event')

    def preparation_fixture(self):
        task, _ = self.pair()
        (self.design / 'review/9.8.7/hcrl-9.8.7-004.pending.md').unlink()
        source = self.root / 'input.xml'; source.write_bytes(b'Pinned fixture input')
        item = dict(path=str(source), bytes=source.stat().st_size, sha256=hashlib.sha256(source.read_bytes()).hexdigest())
        group = dict(added=[], removed=[], changed=[])
        delta = dict(schemaVersion=2, inputs=dict(baseline=item, submitted=item),
                     exceptionalConditions=[], elements=group, relationships=group, views=group,
                     viewNavigation=dict(changedViews=[]))
        path = self.boundary / 'after/architectural-delta.json'
        path.write_text(json.dumps(delta))
        return task, path, source

    def test_preparation_links_layout_event_and_human_checkpoint_without_overwrite(self):
        task, delta, _ = self.preparation_fixture()
        result = evidence.prepare_review(self.root, '9.8.7', '004', delta, task)
        self.assertEqual(result['outcome'], 'PASS')
        self.assertEqual(result['preparation'], 'TARGETED_INTERPRETATION_REQUIRED')
        for key in ('review', 'hcrl', 'report'):
            self.assertEqual(evidence.check_links(Path(result[key])), [])
        self.assertIn('On-Hold', Path(result['review']).read_text())
        self.assertIn('Minutiae-Accepted: [awaiting', Path(result['hcrl']).read_text())
        before = Path(result['hcrl']).read_bytes()
        with self.assertRaisesRegex(ValueError, 'no automatic overwrite'):
            evidence.prepare_review(self.root, '9.8.7', '004', delta, task)
        self.assertEqual(Path(result['hcrl']).read_bytes(), before)

    def test_preparation_rejects_changed_input_and_wrong_evidence_boundary(self):
        task, delta, source = self.preparation_fixture()
        with self.assertRaisesRegex(ValueError, 'selected iteration'):
            evidence.prepare_review(self.root, '9.8.7', '005', delta, task)
        source.write_bytes(b'Tampered')
        with self.assertRaisesRegex(ValueError, 'Pinned input changed'):
            evidence.prepare_review(self.root, '9.8.7', '004', delta, task)
        self.assertFalse((self.design / 'review/9.8.7/change-review.md').exists())

    def test_preparation_preserves_exception_and_unresolved_timestamp(self):
        task, delta, _ = self.preparation_fixture()
        task.write_text('Task-Issued-At: UNRESOLVED\nOriginal event unavailable\n')
        task = task.rename(task.with_name('unresolved-task.md'))
        data = json.loads(delta.read_text()); data['exceptionalConditions'] = [dict(kind='IDENTITY', detail='Ambiguous')]
        delta.write_text(json.dumps(data))
        result = evidence.prepare_review(self.root, '9.8.7', '004', delta, task)
        self.assertEqual(result['outcome'], 'UNRESOLVED')
        self.assertTrue(any('IDENTITY' in x for x in result['validation']['unresolved']))


class SoftwareReviewEvidenceTests(unittest.TestCase):
    """Exercise software targets through real emission/checking and CLI boundaries."""

    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name)
        self.design = self.root / 'enterprise-architecture/design'
        self.target, self.iteration = 'software-9.8.7', '004'
        self.release_file = self.root / 'architecture-release.json'
        self.release_bytes = b'{"version":"9.8.7","previous_version":"9.8.6"}\n'
        self.release_file.write_bytes(self.release_bytes)
        self.pending = self.design / 'review' / self.target / f'hcrl-{self.target}-004.pending.md'
        self.pending.parent.mkdir(parents=True)
        self.pending.write_text('Pending software acceptance; fixture only.\n')

    def pair(self):
        """Emit synthetic authoritative events without reusing real task content."""
        task = evidence.emit_record(self.root, self.target, self.iteration,
            'ai-agent-tasks', 'software-assignment', 'Fixture Backlog Item reference; no acceptance.',
            event='2026-10-21T17:43:22.583+11:00', source='Synthetic instruction event')
        report = evidence.emit_record(self.root, self.target, self.iteration,
            'ai-agent-reports', 'software-result', 'Fixture result, not a Solution Architect decision.')
        return task, report

    def check(self):
        return evidence.check_iteration(self.root, self.target, self.iteration)

    def test_numeric_and_software_targets_coexist_without_reclassifying_or_allocating(self):
        numeric = self.design / 'review/9.8.7/hcrl-9.8.7-004.pending.md'
        numeric.parent.mkdir(parents=True)
        numeric.write_text('Existing Architecture review.\n')
        old_task = evidence.emit_record(self.root, '9.8.7', '004', 'ai-agent-tasks',
            'architecture-task', 'Original fixture', event='2026-10-21T06:43:22Z', source='Fixture')
        protected = {p: p.read_bytes() for p in (numeric, old_task, self.release_file)}
        task, report = self.pair()
        before_check = {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()}
        result = self.check()
        self.assertEqual('PASS', result['outcome'])
        self.assertEqual(2, len(result['records']))
        self.assertTrue(all('/software-9.8.7/' in p for p in result['records']))
        self.assertIn('before/ai-agent-tasks', task.as_posix())
        self.assertIn('after/ai-agent-reports', report.as_posix())
        self.assertEqual(protected, {p: p.read_bytes() for p in protected})
        self.assertEqual(before_check, {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()})

    def test_completed_software_hcrl_is_discovered_without_requiring_pending(self):
        self.pair()
        complete = self.design / 'register' / self.target / f'hcrl-{self.target}-004.complete.md'
        complete.parent.mkdir(parents=True)
        self.pending.rename(complete)
        self.assertEqual('PASS', self.check()['outcome'])

    def test_software_event_mismatch_remains_fail_and_missing_original_remains_unresolved(self):
        task, _ = self.pair()
        task = task.rename(task.with_name('20261021T064323Z-software-assignment.md'))
        self.assertEqual('FAIL', self.check()['outcome'])
        task.write_text('Task-Issued-At: UNRESOLVED\nUnavailable original event; no substitute.\n')
        task.rename(task.with_name('unresolved-software-assignment.md'))
        self.assertEqual('UNRESOLVED', self.check()['outcome'])

    def test_invalid_targets_reject_before_emission_or_path_mutation(self):
        before = {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()}
        targets = ('software-', 'software-9.8', 'software-09.8.7', 'Software-9.8.7',
                   'software-9.8.7-rc.1', 'software-9.8.7+build', 'software-software-9.8.7',
                   'architecture-9.8.7', '../9.8.7', 'software-../9.8.7',
                   'software-9.8.7/other', 'software-9.8.7\\other', '/9.8.7', None)
        for target in targets:
            with self.subTest(target=target):
                with self.assertRaises(ValueError):
                    evidence.emit_record(self.root, target, '004', 'ai-agent-tasks',
                                         'invalid', 'Must not write')
                with self.assertRaises(ValueError):
                    evidence.check_iteration(self.root, target, '004')
        self.assertEqual(before, {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()})

    def test_invalid_software_iteration_and_wrong_role_remain_rejected(self):
        task, _ = self.pair()
        for iteration in ('../004', '000', '4'):
            with self.subTest(iteration=iteration), self.assertRaises(ValueError):
                evidence.boundary_paths(self.root, self.target, iteration)
        wrong = self.design / 'evidence' / self.target / '004/after/ai-agent-tasks'
        wrong.mkdir()
        task.rename(wrong / task.name)
        self.assertEqual('FAIL', self.check()['outcome'])

    def test_software_emission_preserves_exclusive_write_and_event_prefix(self):
        task, _ = self.pair()
        self.assertEqual('20261021T064322Z-software-assignment.md', task.name)
        self.assertIn('2026-10-21T17:43:22.583+11:00', task.read_text())
        before = task.read_bytes()
        with self.assertRaises(FileExistsError):
            evidence.emit_record(self.root, self.target, '004', 'ai-agent-tasks',
                'software-assignment', 'Replacement', event='2026-10-21T17:43:22.583+11:00',
                source='Synthetic conflicting instruction')
        self.assertEqual(before, task.read_bytes())
        self.assertEqual(self.release_bytes, self.release_file.read_bytes())

    def test_software_archimate_preparation_rejects_before_reading_inputs(self):
        before = {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()}
        with self.assertRaisesRegex(ValueError, 'ArchiMate --prepare requires an Architecture target'):
            evidence.prepare_review(self.root, self.target, '004',
                                    self.root / 'missing-delta.json', self.root / 'missing-task.md')
        self.assertEqual(before, {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()})

    def test_software_cli_emits_and_checks_but_rejects_archimate_preparation(self):
        content = self.root / 'issued.md'
        content.write_text('Fixture references Backlog Item/revision; no duplicated specification.\n')
        command = [sys.executable, '-B', str(SCRIPTS / 'architecture_review_evidence.py'),
                   '--repository', str(self.root), '--version', self.target, '--iteration', '004']
        emitted = subprocess.run(command + ['--record-role', 'ai-agent-tasks', '--name', 'cli-task',
            '--content', str(content)], capture_output=True, text=True, timeout=10)
        self.assertEqual(2, emitted.returncode, emitted.stdout + emitted.stderr)
        self.assertEqual('UNRESOLVED', json.loads(emitted.stdout)['outcome'])
        checked = subprocess.run(command, capture_output=True, text=True, timeout=10)
        self.assertEqual(2, checked.returncode, checked.stdout + checked.stderr)
        self.assertEqual('UNRESOLVED', json.loads(checked.stdout)['outcome'])
        before = {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()}
        rejected = subprocess.run(command + ['--prepare', '--delta', 'missing.json',
            '--task', 'missing.md'], capture_output=True, text=True, timeout=10)
        self.assertEqual(1, rejected.returncode, rejected.stdout + rejected.stderr)
        self.assertIn('ArchiMate --prepare requires an Architecture target', rejected.stdout)
        self.assertEqual(before, {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()})


class GovernedTargetTests(unittest.TestCase):
    """Use equal version numbers to expose any loss of the stream prefix."""

    targets = ('1.2.3', 'software-1.2.3', 'paradeigma-1.2.3')
    event = '2026-10-22T01:02:03.456+11:00'
    task_role = 'ai-agent-tasks'
    report_role = 'ai-agent-reports'

    def setUp(self):
        """Seed three independent reviews and unrelated material that must survive."""
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.design = self.root / 'enterprise-architecture/design'
        self.content = self.root / 'body.md'
        self.content.write_text('Synthetic instruction\n')
        (self.root / 'architecture-release.json').write_text('{"version":"1.2.3","previous_version":"1.2.2"}')
        for target in self.targets:
            for path in (self.pending(target), self.design / 'evidence' / target / '002/after/result.md',
                         self.design / 'register' / target / 'history.md'):
                path.parent.mkdir(parents=True)
                path.write_text(target)
        publication = self.design / 'archimate/published/1.2.3/model.xml'
        publication.parent.mkdir(parents=True)
        publication.write_text('Frozen fixture')

    def pending(self, target):
        """Build the expected review path independently of the production helper."""
        return self.design / 'review' / target / f'hcrl-{target}-001.pending.md'

    def inventory(self):
        """Include empty directories so even a rejected mkdir is observable."""
        return {p: p.read_bytes() if p.is_file() else None for p in self.root.rglob('*')}

    def cli(self, target, *args, iteration='001', status=0):
        """Exercise the public command and require its exit code and JSON to agree."""
        result = subprocess.run(
            [sys.executable, '-B', str(SCRIPTS / 'architecture_review_evidence.py'),
             '--repository', str(self.root), '--version', target, '--iteration', iteration, *args],
            capture_output=True, text=True, timeout=10)
        self.assertEqual(status, result.returncode, result.stdout + result.stderr)
        data = json.loads(result.stdout)
        self.assertEqual(('PASS', 'FAIL', 'UNRESOLVED')[status], data['outcome'])
        return data

    def test_pending_and_registered_discovery_never_borrows_another_stream(self):
        """A missing record must fail even when both siblings have the same version."""
        for key, kind in zip(self.targets, ('architecture', 'software', 'paradeigma')):
            with self.subTest(key=key):
                self.assertEqual(kind, evidence.review_target_kind(key))
                self.assertEqual(key, self.cli(key)['version'])
                pending = self.pending(key)
                complete = self.design / 'register' / key / f'hcrl-{key}-001.complete.md'
                pending.rename(complete)
                self.assertEqual('PASS', evidence.check_iteration(self.root, key, '001')['outcome'])
                self.assertEqual(key, self.cli(key)['version'])
                complete.unlink()
                before = self.inventory()
                with self.assertRaisesRegex(ValueError, 'No corresponding HCRL'):
                    evidence.check_iteration(self.root, key, '001')
                self.assertIn('No corresponding HCRL', self.cli(key, status=1)['errors'][0])
                self.assertEqual(before, self.inventory())
                pending.write_text(key)

    def test_api_and_cli_round_trips_are_local_and_exclusive(self):
        """Identical event times and names are legal only in distinct namespaces."""
        for key in self.targets:
            with self.subTest(key=key):
                before = self.inventory()
                boundary = self.design / 'evidence' / key / '001'
                task = evidence.emit_record(self.root, key, '001', self.task_role, 'issue',
                                            'Task', event=self.event, source='Fixture')
                self.assertEqual(boundary / 'before/ai-agent-tasks/20261021T140203Z-issue.md', task)
                self.assertIn(self.event, task.read_text())
                self.cli(key, status=2)  # Report side is still absent.
                report = evidence.emit_record(self.root, key, '001', self.report_role, 'result',
                                              f'[Task]({evidence.relative_link(boundary / "after/ai-agent-reports/r.md", task)})')
                self.assertEqual([], evidence.check_links(report))
                self.assertIsNone(evidence.check_event(report, 'Report-Produced-At'))
                for role, side in ((self.task_role, 'before'), (self.report_role, 'after')):
                    args = ('--record-role', role, '--name', 'cli', '--content', str(self.content),
                            '--event', self.event, '--event-source', 'Fixture')
                    emitted = Path(self.cli(key, *args)['record'])
                    self.assertEqual(boundary / side / role / '20261021T140203Z-cli.md', emitted)
                    unchanged = self.inventory()
                    self.cli(key, *args, status=1)
                    self.assertEqual(unchanged, self.inventory())
                checked = self.cli(key)
                self.assertEqual(checked, evidence.check_iteration(self.root, key, '001'))
                self.assertEqual(4, len(checked['records']))
                self.assertTrue(all(path.startswith(f'evidence/{key}/001/') for path in checked['records']))
                self.assertEqual(before, {p: data for p, data in self.inventory().items()
                                          if not p.is_relative_to(boundary)})
                with self.assertRaises(FileExistsError):
                    evidence.emit_record(self.root, key, '001', self.task_role, 'issue',
                                         'Duplicate', event=self.event, source='Fixture')
                task.rename(task.with_name('20261021T140204Z-issue.md'))
                self.assertIn('filename must begin', self.cli(key, status=1)['errors'][0])

    def test_unavailable_time_and_wrong_role_are_distinct(self):
        """Uncertain timing stays visible while a misplaced record fails validation."""
        for key in self.targets:
            with self.subTest(key=key):
                task = Path(self.cli(key, '--record-role', self.task_role, '--content', str(self.content),
                                     '--name', 'unknown', status=2)['record'])
                self.assertEqual('unresolved-unknown.md', task.name)
                evidence.emit_record(self.root, key, '001', self.report_role, 'report', 'Result')
                self.assertEqual(1, len(self.cli(key, status=2)['unresolved']))
                with self.assertRaises(ValueError):
                    evidence.emit_record(self.root, key, '001', 'other', 'bad', 'Invalid role')
                task.parent.rename(task.parents[2] / 'after' / self.task_role)
                self.assertIn('belongs directly under', self.cli(key, status=1)['errors'][0])

    def test_reject_invalid_boundaries_before_loading_content(self):
        """A missing file makes a premature CLI read distinguishable from target rejection."""
        invalid = ('unknown-1.2.3', 'Paradeigma-1.2.3', 'software-paradeigma-1.2.3',
                   'paradeigma-software-1.2.3', 'paradeigma-paradeigma-1.2.3', 'paradeigma-01.2.3',
                   'paradeigma-1.2', 'paradeigma-1.2.3-rc.1', 'paradeigma-1.2.3+meta',
                   'paradeigma-../1.2.3', '../1.2.3', 'paradeigma-1.2.3/other', '1.2.3-')
        cases = [(key, '001', 'target') for key in invalid]
        cases += [(key, it, 'iteration') for key in self.targets for it in ('000', '01', '../001')]
        before = self.inventory()
        for key, iteration, reason in cases:
            with self.subTest(key=key, iteration=iteration):
                with self.assertRaisesRegex(ValueError, reason):
                    evidence.emit_record(self.root, key, iteration, self.task_role, 'bad', 'Invalid')
                with self.assertRaisesRegex(ValueError, reason):
                    evidence.check_iteration(self.root, key, iteration)
                result = self.cli(key, '--record-role', self.task_role, '--name', 'bad',
                                  '--content', 'missing.md', iteration=iteration, status=1)
                self.assertIn(reason, result['errors'][0])
                self.assertEqual(before, self.inventory())

    def test_preparation_rejects_implementation_targets_before_access(self):
        """Exercise both entry points with inputs that cannot be consumed."""
        before = self.inventory()
        for key in self.targets[1:]:
            with self.subTest(key=key):
                message = 'ArchiMate --prepare requires an Architecture target'
                with self.assertRaisesRegex(ValueError, message):
                    evidence.prepare_review(self.root, key, '001', None, None)
                result = self.cli(key, '--prepare', '--delta', 'missing.json', '--task', 'missing.md', status=1)
                self.assertIn(message, result['errors'][0])
                self.assertEqual(before, self.inventory())

    def test_architecture_preparation_refuses_sibling_inputs(self):
        """Reject a Task or delta belonging to a different stream before writing a review."""
        arch, software, paradeigma = [self.design / 'evidence' / k / '001' for k in self.targets]
        before = self.inventory()
        for task_root, delta_root in ((software, arch), (arch, paradeigma)):
            with self.assertRaisesRegex(ValueError, 'selected iteration'):
                evidence.prepare_review(self.root, '1.2.3', '001', delta_root / 'after/delta.json',
                                        task_root / 'before/ai-agent-tasks/task.md')
            self.assertEqual(before, self.inventory())
