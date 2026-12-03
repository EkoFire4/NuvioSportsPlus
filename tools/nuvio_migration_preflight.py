"""Opt-in original-account pairing preflight. No account data is read or written."""
import os
import json
import secrets
import urllib.request
import urllib.error
import urllib.parse

def main():
    if os.environ.get("NUVIO_MIGRATION_AUTHORIZED") != "yes":
        raise SystemExit("Explicit original-service authorization required.")
    base = os.environ["NUVIO_MIGRATION_URL"].rstrip("/")
    key = os.environ["NUVIO_MIGRATION_PUBLIC_KEY"]
    parsed = urllib.parse.urlsplit(base)
    if parsed.scheme != "https" or not parsed.hostname or parsed.username or parsed.password or parsed.query or parsed.fragment:
        raise SystemExit("Invalid HTTPS backend URL")
    if not key.startswith("sb_publishable_"):
        import base64
        try:
            part = key.split(".")[1]
            claims = json.loads(base64.urlsafe_b64decode(part + "=" * (-len(part) % 4)))
            if claims.get("role") != "anon":
                raise ValueError()
        except Exception:
            raise SystemExit("Only public client keys accepted")
    class NoRedirect(urllib.request.HTTPRedirectHandler):
        def redirect_request(self, *args, **kwargs):
            return None
    opener = urllib.request.build_opener(NoRedirect())
    payload = {"p_device_nonce": secrets.token_hex(32),
               "p_redirect_base_url": "https://nuvio.tv/link",
               "p_device_type": "tv",
               "p_device_name": "SportsPlus migration preflight"}
    req = urllib.request.Request(base + "/rest/v1/rpc/start_device_login_session",
        data=json.dumps(payload).encode(), headers={"apikey": key,
        "Content-Type": "application/json", "Accept": "application/json"}, method="POST")
    try:
        with opener.open(req, timeout=20) as response:
            result = json.loads(response.read(65536))
            row = result[0] if isinstance(result, list) and result else {}
            if not isinstance(row, dict) or not row.get("device_code") or not row.get("user_code"):
                raise SystemExit("Unexpected session response")
            print("Session generation succeeded; session discarded without approval.")
    except urllib.error.HTTPError as error:
        raise SystemExit("Session generation HTTP " + str(error.code))
    except urllib.error.URLError:
        raise SystemExit("Backend connection failed")

if __name__ == "__main__":
    main()
