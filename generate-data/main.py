import argparse
import json
import requests

from loguru import logger

BASE_MCT_ENDPOINT = "http://localhost:8088/mct/"
DEFAULT_OUTPUT_BASE_PATH = "/home/cecilemurray/measure-calculation-tools/generated"    

def main(n: int, measure_num: str, output_path: str) -> None:
    url = f"{BASE_MCT_ENDPOINT}$generate-patient-data?numTestCases={n}"
    response = requests.get(url, timeout=600)
    if response.status_code not in [200, 201]:
        logger.error(f"Request failed: status_code {response.status_code}")
        raise Exception
    
    output_file = output_path + f"/{measure_num.lower()}/{n}_mct_bundles.json"

    with open(output_file, 'w') as f:
        f.write(json.dumps(response.json(), indent=4))

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--n", required=True, help="Number of test patients to generate")
    parser.add_argument("--measure", default="CMS104", help="Measure ID to generate for")
    parser.add_argument(
        "--output-path",
        required=False,
        default=DEFAULT_OUTPUT_BASE_PATH,
        help="File path in which to dump results"
    )
    args = parser.parse_args()

    main(args.n, args.measure, args.output_path)

