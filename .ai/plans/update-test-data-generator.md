Prompt
> Describe how to update this CQL so it will generate patients for CMS104 as of the 2025-dqm repo. We're also going to need to update some other things in this MCT tool and I want you to list out those steps as well. I think valuesets and library resources are a part of that

The big shift is that the 2025 DQM CMS104 measure is QI-Core 6 and no longer matches this generator’s older QI-Core 4-ish assumptions. The target measure is CMS104FHIRSTKDCAntithrombotic.cql (line 1), and it depends on TJCOverall.cql (line 1), CQMCommon.cql (line 1), QICoreCommon.cql (line 1), SDE, and FHIRHelpers.

Generator CQL
Update CMS104TestDataGenerator.cql (line 1), not only 2026CMS104TestDataGenerator.cql, because PatientDataGeneratorService hardcodes CMS104TestDataGenerator.cql.

Key generator changes:

Align the measurement period with DQM: Interval[@2026-01-01T00:00:00.000Z, @2027-01-01T00:00:00.000Z). Make sure random encounter ends stay inside that interval.

Replace hard-coded code lists with the 2025 DQM expansions, especially:
Antithrombotic Therapy for Ischemic Stroke, Medical Reason For Not Providing Treatment, Patient Refusal, Pharmacological Contraindications, Nonelective Inpatient Encounter, Ischemic Stroke, comfort/discharge value sets.

Add Claim generation. This is crucial: 2025 TJC."Ischemic Stroke Encounter" calls hasPrincipalDiagnosisOf, and QI-Core 6 resolves principal diagnosis through Claim.diagnosis plus Claim.item.encounter, not just Encounter.diagnosis.

Update denominator exception generation:
use qicore-medicationnotrequested for MedicationNotRequested cases with doNotPerform: true, reasonCode, community/discharge category, status active|completed, and intent in the allowed order intents.

Add the TaskRejected exception path:
generate Task with profile qicore-taskrejected, status rejected, code task-code#fulfill, focus referencing the antithrombotic MedicationRequest, and statusReason in Medical Reason or Patient Refusal.

Add pharmacological contraindication cases:
generate a normal MedicationRequest coded from Pharmacological Contraindications For Antithrombotic Therapy, not a do-not-perform antithrombotic request.

Expand denominator exclusions:
current generator mostly covers discharge disposition. Add comfort-measure exclusions via ServiceRequest or Procedure during hospitalization.

Update BuildBundleEntry to support new resource types:
Claim, Task, and Procedure if you use procedure comfort measures.

MCT Config Steps

Replace/add the measure and library resources in measures-bundle.json (line 1) from:
connectathon/dqm-content-qicore-2025/input/resources/measure/CMS104FHIRSTKDCAntithrombotic.json
and libraries:
CMS104FHIRSTKDCAntithrombotic, TJCOverall, CQMCommon, QICoreCommon, SupplementalDataElements, FHIRHelpers.

Update terminology-bundle.json (line 1) from the DQM value set JSON files. The current MCT bundle has stale expansions, for example Patient Refusal is 20210220 with 126 codes, while DQM uses 20250206 with 18 codes; Nonelective Inpatient Encounter also changes from 8 codes to 3.

Update application.yaml (line 1) from QI-Core 4.1.1 / US Core 3.1.1 to QI-Core 6.0.0 and the matching US Core dependency used by the DQM content, otherwise validation will reject the new profiles like qicore-medicationnotrequested, qicore-taskrejected, and qicore-claim.

Check the evaluator/translator dependencies. The DQM CQL is using QICore version '6.0.0'; if MCT’s current cql-evaluator/translator stack cannot compile or execute it cleanly, update those dependencies or use the precompiled ELM in the DQM Library resources.

Regenerate or update any bundled sample patient data, especially facility-a-bundle.json (line 1), because old generated patients lack Claims, TaskRejected resources, and MedicationNotRequested profiles.

The shortest safe path: first update measure/libraries/terminology/IG packages, then update the generator to emit Claim + QI-Core 6 medication/task patterns, then regenerate facility bundles and run the gather/evaluate tests.