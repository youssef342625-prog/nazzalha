import os
import re
import json
import socket
import ipaddress
import subprocess
from urllib.parse import urlparse, quote

import requests
from flask import Flask, request, jsonify, Response, send_from_directory, stream_with_context

app = Flask(__name__, static_folder="static", static_url_path="")

MEDIA_EXTS = (".mp4", ".webm", ".mov", ".mkv", ".avi", ".m4v", ".mp3", ".m4a")
YTDLP_TIMEOUT = 45
UA = {
    "User-Agent": "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 "
                  "(KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36"
}


def is_public_http(url):
    """Only allow plain http(s) links to public internet hosts."""
    try:
        p = urlparse(url)
        if p.scheme not in ("http", "https") or not p.hostname:
            return False
        for info in socket.getaddrinfo(p.hostname, None):
            ip = ipaddress.ip_address(info[4][0])
            if (ip.is_private or ip.is_loopback or ip.is_link_local
                    or ip.is_reserved or ip.is_multicast):
                return False
        return True
    except Exception:
        return False


def safe_name(name):
    name = re.sub(r'[\\/:*?"<>|]+', " ", (name or "video")).strip() or "video"
    return name[:80]


def head_content(url):
    try:
        h = requests.head(url, headers=UA, allow_redirects=True, timeout=10)
        return h.headers
    except Exception:
        return {}


def looks_direct(url, headers):
    path = urlparse(url).path.lower()
    if any(path.endswith(e) for e in MEDIA_EXTS):
        return True
    ctype = (headers.get("content-type") or "").lower()
    return ctype.startswith("video/") or ctype.startswith("audio/")


def arabic_error(stderr):
    m = (stderr or "").lower()
    if "not a bot" in m or "sign in to confirm" in m:
        return "يوتيوب قافل التحميل من السيرفر دلوقتي وطالب تسجيل دخول. جرّب رابط تاني، ودي حاجة لسه بنحلها."
    if "tiktok" in m:
        return "تيك توك رافض السيرفر دلوقتي. دي من الحاجات اللي لسه بنشتغل عليها."
    if "login" in m or "private" in m or "cookies" in m:
        return "الفيديو ده محتاج تسجيل دخول أو فيديو خاص."
    if "unsupported" in m or "no video" in m or "unable to" in m:
        return "الرابط ده مش مدعوم أو مفيهوش فيديو واضح."
    return "حصلت مشكلة في تجهيز الفيديو. اتأكد من الرابط وجرب تاني."


@app.post("/api/info")
def info():
    data = request.get_json(silent=True) or {}
    url = (data.get("url") or "").strip()
    if not url:
        return jsonify(ok=False, error="الصق الرابط الأول."), 400
    if not is_public_http(url):
        return jsonify(ok=False, error="الرابط مش صالح. لازم يبدأ بـ http أو https."), 400

    headers = head_content(url)
    if looks_direct(url, headers):
        title = os.path.basename(urlparse(url).path) or "video"
        size = None
        try:
            size = int(headers.get("content-length") or 0) or None
        except Exception:
            pass
        return jsonify(ok=True, kind="direct", title=safe_name(title), size=size)

    try:
        r = subprocess.run(
            ["yt-dlp", "--no-playlist", "--no-warnings", "-J", url],
            capture_output=True, text=True, timeout=YTDLP_TIMEOUT)except subprocess.TimeoutExpired:
        return jsonify(ok=False, error="الموقع خد وقت طويل. جرّب تاني."), 502
    if r.returncode != 0:
        return jsonify(ok=False, error=arabic_error(r.stderr)), 502
    try:
        meta = json.loads(r.stdout)
    except Exception:
        return jsonify(ok=False, error="حصلت مشكلة في قراءة بيانات الفيديو."), 502
    return jsonify(
        ok=True,
        kind="ytdlp",
        title=safe_name(meta.get("title")),
        thumbnail=meta.get("thumbnail"),
        duration=meta.get("duration"),
        site=meta.get("extractor_key") or meta.get("extractor"),
    )


@app.get("/api/download")
def download():
    url = (request.args.get("url") or "").strip()
    if not is_public_http(url):
        return "رابط مش صالح", 400

    headers = head_content(url)
    if looks_direct(url, headers):
        def gen():
            with requests.get(url, headers=UA, stream=True, timeout=30) as r:
                for chunk in r.iter_content(1024 * 256):
                    yield chunk

        fname = safe_name(os.path.basename(urlparse(url).path) or "video.mp4")
        return Response(
            stream_with_context(gen()),
            headers={
                "Content-Disposition": "attachment; filename*=UTF-8''" + quote(fname),
                "Content-Type": headers.get("content-type") or "application/octet-stream",
            })

    try:
        meta = subprocess.run(
            ["yt-dlp", "--no-playlist", "--no-warnings", "--get-title", url],
            capture_output=True, text=True, timeout=30)
        first = meta.stdout.strip().splitlines()
        title = safe_name(first[0]) if first else "video"
    except Exception:
        title = "video"

    proc = subprocess.Popen(
        ["yt-dlp", "--no-playlist", "--no-warnings",
         "-f", "b[ext=mp4]/b", "-o", "-", url],
        stdout=subprocess.PIPE, stderr=subprocess.DEVNULL)

    def stream():
        try:
            while True:
                chunk = proc.stdout.read(1024 * 256)
                if not chunk:
                    break
                yield chunk
        finally:
            proc.kill()

    return Response(
        stream_with_context(stream()),
        headers={
            "Content-Disposition": "attachment; filename*=UTF-8''" + quote(title + ".mp4"),
            "Content-Type": "video/mp4",
        })


@app.get("/")
def home():
    return send_from_directory("static", "index.html")


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.environ.get("PORT", "8000")))
