#!/usr/bin/env python3
#
# Copyright 2023 OpenSPG Authors
#
# Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
# in compliance with the License. You may obtain a copy of the License at
#
# http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software distributed under the License
# is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
# or implied.

import argparse
import contextlib
import ctypes
import importlib
import io
import json
import os
import sys
import threading
import time
import traceback
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

_instances = {}
_invoke_lock = threading.Lock()


def _json_response(handler, status, payload):
    body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    handler.send_response(status)
    handler.send_header("Content-Type", "application/json; charset=utf-8")
    handler.send_header("Content-Length", str(len(body)))
    handler.end_headers()
    handler.wfile.write(body)


def _read_json(handler):
    length = int(handler.headers.get("Content-Length", "0"))
    body = handler.rfile.read(length).decode("utf-8") if length else "{}"
    return json.loads(body)


def _extend_python_path(python_paths):
    if not python_paths:
        return
    paths = []
    for part in str(python_paths).split(";"):
        paths.extend(part.split(os.pathsep))
    for path in reversed([path for path in paths if path]):
        if path not in sys.path:
            sys.path.insert(0, path)


def _init_project(request):
    project_id = request.get("projectId")
    if project_id is None:
        return
    project_id = str(project_id)
    host_addr = request.get("hostAddr") or ""
    os.environ["KAG_PROJECT_ID"] = project_id
    os.environ["KAG_PROJECT_HOST_ADDR"] = host_addr
    python_env = request.get("pythonEnv") or "kag."
    module_name = python_env + "bridge.spg_server_bridge"
    bridge_module = importlib.import_module(module_name)
    bridge_module.init_kag_config(project_id, host_addr)


def _new_instance(cls, params, params_prefix):
    if not params:
        return cls()
    if params_prefix == "*":
        if isinstance(params, (list, tuple)):
            return cls(*params)
        return cls(*list(params.values()))
    return cls(**params)


def _instance_for(request):
    params = request.get("params") or {}
    cache_key = json.dumps(
        {
            "projectId": request.get("projectId"),
            "hostAddr": request.get("hostAddr"),
            "modulePath": request.get("modulePath"),
            "className": request.get("className"),
            "params": params,
            "paramsPrefix": request.get("paramsPrefix") or "",
        },
        sort_keys=True,
        ensure_ascii=False,
    )
    if cache_key not in _instances:
        module = importlib.import_module(request["modulePath"])
        cls = getattr(module, request["className"])
        _instances[cache_key] = _new_instance(cls, params, request.get("paramsPrefix") or "")
    return _instances[cache_key]


def _normalize(value):
    if value is None or isinstance(value, (str, int, float, bool)):
        return value
    if isinstance(value, dict):
        return {str(key): _normalize(item) for key, item in value.items()}
    if isinstance(value, (list, tuple, set)):
        return [_normalize(item) for item in value]
    if hasattr(value, "to_dict"):
        return _normalize(value.to_dict())
    return str(value)


class WorkerHandler(BaseHTTPRequestHandler):
    server_version = "OpenSPGPythonWorker/1.0"

    def log_message(self, fmt, *args):
        sys.stdout.write(fmt % args + "\n")
        sys.stdout.flush()

    def do_GET(self):
        if self.path == "/health":
            _json_response(self, 200, {"success": True})
            return
        if self.path == "/shutdown":
            _json_response(self, 200, {"success": True})
            threading.Thread(target=self.server.shutdown, daemon=True).start()
            return
        _json_response(self, 404, {"success": False, "message": "not found"})

    def do_POST(self):
        if self.path != "/invoke":
            _json_response(self, 404, {"success": False, "message": "not found"})
            return
        captured_stdout = io.StringIO()
        try:
            request = _read_json(self)
            with _invoke_lock:
                with contextlib.redirect_stdout(captured_stdout):
                    _extend_python_path(request.get("pythonPaths"))
                    _init_project(request)
                    instance = _instance_for(request)
                    method = getattr(instance, request["method"])
                    result = method(*(request.get("args") or []))
            _json_response(self, 200, {"success": True, "result": _normalize(result)})
        except Exception as exc:
            stdout_tail = captured_stdout.getvalue()[-4000:]
            _json_response(
                self,
                200,
                {
                    "success": False,
                    "errorType": exc.__class__.__name__,
                    "message": str(exc),
                    "traceback": traceback.format_exc(),
                    "stdout": stdout_tail,
                },
            )


def _parent_is_alive(parent_pid):
    if parent_pid <= 0:
        return True
    if os.name == "nt":
        synchronize = 0x00100000
        wait_timeout = 0x00000102
        kernel32 = ctypes.windll.kernel32
        handle = kernel32.OpenProcess(synchronize, False, int(parent_pid))
        if not handle:
            return False
        try:
            return kernel32.WaitForSingleObject(handle, 0) == wait_timeout
        finally:
            kernel32.CloseHandle(handle)
    try:
        os.kill(parent_pid, 0)
        return True
    except ProcessLookupError:
        return False
    except PermissionError:
        return True


def _watch_parent(server, parent_pid):
    if parent_pid <= 0:
        return
    while True:
        time.sleep(1.0)
        if not _parent_is_alive(parent_pid):
            print("parent process %s exited; stopping python worker" % parent_pid, flush=True)
            server.shutdown()
            return


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, required=True)
    parser.add_argument("--parent-pid", type=int, default=-1)
    args = parser.parse_args()
    server = ThreadingHTTPServer((args.host, args.port), WorkerHandler)
    threading.Thread(target=_watch_parent, args=(server, args.parent_pid), daemon=True).start()
    print("python worker listening on %s:%s" % (args.host, args.port), flush=True)
    server.serve_forever()


if __name__ == "__main__":
    main()
