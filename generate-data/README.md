# Test Patient Data Generation

MCT has an endpoint `$generate-patient-data` that will generate synthetic patient data as JSON bundles using CQL targeted at a measure's .

To produce a synthetic patient cohort of size `N`, run `uv run python main.py --n N --output-dir <your-output-dir`.

The resulting bundles can then be posted to a FHIR server in the usual way. In the QTAS case, qtas-synthia contains utilities for this.

## Outstanding features

Currently MCT only supports data generation for CMS104. Future work can enable data generation for more measures.