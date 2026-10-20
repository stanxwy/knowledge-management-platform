# infra
## load docker images
```bash
D:\docker>load_images.bat
===== 导入 images\attu.tar =====
Loaded image: zilliz/attu:v2.5.10
===== 导入 images\elasticsearch.tar =====
Loaded image: docker.elastic.co/elasticsearch/elasticsearch:8.19.6
===== 导入 images\kibana.tar =====

D:\docker>docker load -i images\redis.tar
Loaded image: redis:7.4.11

D:\docker>docker load -i images\milvus-etcd.tar
Loaded image: quay.io/coreos/etcd:v3.5.18

D:\docker>docker load -i images\milvus-minio.tar
Loaded image: minio/minio:RELEASE.2023-03-20T20-16-18Z

D:\docker>docker load -i images\milvus.tar
Loaded image: milvusdb/milvus:v2.5.5

D:\docker>docker load -i images\minio.tar
Loaded image: quay.io/minio/minio:RELEASE.2024-12-18T13-15-44Z

D:\docker>docker load -i images\mongo.tar
Loaded image: mongo:latest

D:\docker>docker load -i images\kibana.tar
Loaded image: docker.elastic.co/kibana/kibana:8.19.6

```


## start docker compose
```bash
PS D:\knowledge-management-platform\docker> docker compose up -d
[+] up 11/11
 ✔ Network kmp                           Created                                                                                                                                                              0.1s
 ✔ Container kmp-elasticsearch           Healthy                                                                                                                                                             71.7s
 ✔ Container knowledge-milvus-minio      Started                                                                                                                                                              3.5s
 ✔ Container kmp-redis                   Started                                                                                                                                                              3.0s
 ✔ Container kmp-mysql                   Started                                                                                                                                                              3.3s
 ✔ Container knowledge-milvus-etcd       Started                                                                                                                                                              2.8s
 ✔ Container knowledge-mongo             Started                                                                                                                                                              3.6s
 ✔ Container knowledge-minio             Started                                                                                                                                                              3.4s
 ✔ Container knowledge-milvus-standalone Started                                                                                                                                                              2.8s
 ✔ Container kmp-kibana                  Started                                                                                                                                                             71.0s
 ✔ Container knowledge-milvus-attu       Started                                                                                                                                                              3.0s
PS D:\code\atguigu\knowledge-management-platform\docker> 
```

# knowledge_base (python)
## sync uv dependencies for knowledge_base project
```bash
PS D:\knowledge-management-platform\src\knowledge_base> uv sync
Using CPython 3.12.11
Creating virtual environment at: .venv
Resolved 173 packages in 43.54s
      Built logger==1.4
Prepared 94 packages in 17m 32s
░░░░░░░░░░░░░░░░░░░░ [0/147] Installing wheels...warning: Failed to hardlink files; falling back to full copy. This may lead to degraded performance.
         If the cache and target directories are on different filesystems, hardlinking may not be supported.
         If this is intentional, set `export UV_LINK_MODE=copy` or use `--link-mode=copy` to suppress this warning.
Installed 147 packages in 42.05s
 + accelerate==1.15.0
 + aiohappyeyeballs==2.7.1
 + aiohttp==3.14.5
 + aiosignal==1.4.0
 + annotated-doc==0.0.5
 + annotated-types==0.8.0
 + anyio==4.15.1
 + argon2-cffi==25.1.0
 + argon2-cffi-bindings==26.1.0
 + attrs==26.1.0
 + cachetools==7.2.4
 + certifi==2026.10.19
 + cffi==2.1.1
 + charset-normalizer==3.5.2
 + click==8.5.0
 + cloudpickle==3.1.2
 + colorama==0.4.6
 + colorlog==6.12.0
 + cryptography==50.0.2
 + dashscope==1.27.8
 + datasets==5.0.1
 + dill==0.4.1
 + distro==1.9.0
 + dnspython==2.9.0
 + fastapi==0.150.0
 + filelock==4.2.4
 + flagembedding==1.4.2
 + flatbuffers==25.12.19
 + frozenlist==1.8.0
 + fsspec==2026.6.0
 + grandalf==0.8
 + griffelib==2.4.0
 + grpcio==1.84.0
 + h11==0.16.0
 + httpcore==1.0.9
 + httpcore2==2.15.1
 + httptools==0.9.0
 + httpx==0.28.1
 + httpx-sse==0.4.3
 + httpx2==2.15.1
 + huggingface-hub==0.36.2
 + idna==3.20
 + ir-datasets==0.6.3
 + jinja2==3.1.6
 + jiter==0.17.0
 + joblib==1.6.0
 + jsonpatch==1.36
 + jsonpointer==3.4
 + jsonschema==4.26.0
 + jsonschema-specifications==2025.9.1
 + langchain==1.4.6
 + langchain-core==1.6.12
 + langchain-openai==1.7.2
 + langchain-protocol==0.0.19
 + langchain-text-splitters==1.1.3
 + langgraph==1.2.16
 + langgraph-checkpoint==4.3.0
 + langgraph-prebuilt==1.1.1
 + langgraph-sdk==0.4.8
 + langsmith==0.14.11
 + logger==1.4
 + lxml==6.1.3
 + lz4==4.4.5
 + markdown-it-py==4.2.0
 + markupsafe==3.0.4
 + mcp==2.3.0
 + mcp-types==2.3.0
 + mdurl==0.1.2
 + minio==7.2.20
 + modelscope==1.40.2
 + modelscope-hub==0.4.6
 + mpmath==1.3.0
 + multidict==7.1.0
 + multiprocess==0.70.19
 + narwhals==2.27.1
 + networkx==3.7
 + numpy==2.5.4
 + onnxruntime==1.31.0
 + openai==3.35.1
 + openai-agents==0.24.0
 + opentelemetry-api==1.45.1
 + orjson==3.13.0
 + ormsgpack==1.13.0
 + packaging==26.3
 + pandas==3.0.6
 + peft==0.21.2
 + pillow==13.0.0
 + propcache==0.5.4
 + protobuf==7.36.2
 + psutil==7.2.2
 + pyarrow==26.0.0
 + pycparser==3.11
 + pycryptodome==4.1.0
 + pydantic==2.14.1
 + pydantic-core==2.50.1
 + pygments==2.21.0
 + pyjwt==2.15.1
 + pymilvus==3.0.2
 + pymilvus-model==0.3.4
 + pymongo==4.19.0
 + pyparsing==3.3.3
 + python-dateutil==2.9.0.post0
 + python-dotenv==1.2.4
 + python-multipart==0.0.32
 + pywin32==312
 + pyyaml==6.0.3
 + referencing==0.37.0
 + regex==2026.9.29
 + requests==2.34.2
 + requests-toolbelt==1.0.0
 + rich==15.0.0
 + rpds-py==2026.9.1
 + safetensors==0.8.0
 + scikit-learn==1.9.1
 + scipy==1.18.1
 + sentence-transformers==5.7.0
 + sentencepiece==0.2.2
 + setuptools==81.0.0
 + shellingham==1.5.4
 + six==1.17.0
 + sniffio==1.3.1
 + sse-starlette==3.5.0
 + starlette==1.9.0
 + sympy==1.14.0
 + tenacity==9.2.1
 + threadpoolctl==3.7.0
 + tiktoken==0.14.0
 + tokenizers==0.22.2
 + torch==2.11.0+cu128
 + torchaudio==2.11.0+cu128
 + torchvision==0.26.0+cu128
 + tqdm==4.70.1
 + transformers==4.57.6
 + truststore==0.10.5
 + typer==0.27.3
 + typing-extensions==4.16.0
 + typing-inspection==0.4.4
 + tzdata==2026.5
 + urllib3==2.8.0
 + uuid-utils==0.18.0
 + uvicorn==0.54.0
 + watchfiles==1.3.0
 + websocket-client==1.9.2
 + websockets==16.1.1
 + xxhash==4.0.2
 + yarl==1.25.1
 + zstandard==0.25.0
```

## run knowledge_base
```bash
PS D:\knowledge-management-platform\src\knowledge_base> uv run uvicorn atguigu.web.api.import_router:app --host 0.0.0.0 --port 8000 --reload
INFO:     Will watch for changes in these directories: ['D:\\knowledge-management-platform\\src\\knowledge_base']
INFO:     Uvicorn running on http://0.0.0.0:8000 (Press CTRL+C to quit)
INFO:     Started reloader process [26312] using WatchFiles
INFO:     Started server process [35120]
INFO:     Waiting for application startup.
INFO:     Application startup complete.
INFO:     127.0.0.1:48188 - "GET /docs HTTP/1.1" 200 OK
INFO:     127.0.0.1:48188 - "GET /openapi.json HTTP/1.1" 200 OK

D:\knowledge-management-platform\src\knowledge_base>uv run uvicorn atguigu.web.api.query_router:app --host 0.0.0.0 --port 8001 --reload
INFO:     Will watch for changes in these directories: ['D:\\knowledge-management-platform\\src\\knowledge_base']
INFO:     Uvicorn running on http://0.0.0.0:8001 (Press CTRL+C to quit)
INFO:     Started reloader process [19792] using WatchFiles
INFO:     Started server process [33076]
INFO:     Waiting for application startup.
INFO:     Application startup complete.
INFO:     127.0.0.1:2180 - "GET /docs HTTP/1.1" 200 OK
INFO:     127.0.0.1:2180 - "GET /openapi.json HTTP/1.1" 200 OK

```

# backend (java)
## run backend
```bash

```

# frontend (vue)
## run frontend
```bash
D:\knowledge-management-platform\src\frontend>npm i
npm warn deprecated urix@0.1.0: Please see https://github.com/lydell/urix#deprecated
npm warn deprecated stable@0.1.8: Modern JS already guarantees Array#sort() is a stable sort, so this library is deprecated. See the compatibility table on MDN: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Array/sort#browser_compatibility
npm warn deprecated source-map-url@0.4.1: See https://github.com/lydell/source-map-url#deprecated
npm warn deprecated lodash.isequal@4.5.0: This package is deprecated. Use require('node:util').isDeepStrictEqual instead.
npm warn deprecated source-map-resolve@0.5.3: See https://github.com/lydell/source-map-resolve#deprecated
npm warn deprecated resolve-url@0.2.1: https://github.com/lydell/resolve-url#deprecated
npm warn deprecated sourcemap-codec@1.4.8: Please use @jridgewell/sourcemap-codec instead

added 529 packages in 2m

134 packages are looking for funding
  run `npm fund` for details
npm warn allow-scripts 4 packages have install scripts not yet covered by allowScripts:
npm warn allow-scripts   @parcel/watcher@2.6.0 (install: node scripts/build-from-source.js)
npm warn allow-scripts   vue-demi@0.14.10 (postinstall: node -e "try{require('./scripts/postinstall.js')}catch(e){}")
npm warn allow-scripts   vue-demi@0.14.10 (postinstall: node -e "try{require('./scripts/postinstall.js')}catch(e){}")
npm warn allow-scripts   esbuild@0.25.12 (postinstall: node install.js)
npm warn allow-scripts
npm warn allow-scripts Run `npm approve-scripts --allow-scripts-pending` to review, or `npm approve-scripts <pkg>` to allow.

D:\knowledge-management-platform\src\frontend>npm run dev

> ruoyi@3.9.2 dev
> vite


  VITE v6.4.1  ready in 32379 ms

  ➜  Local:   http://localhost:80/
  ➜  Network: http://172.29.240.1:80/
  ➜  Network: http://172.22.32.1:80/
  ➜  Network: http://169.254.213.166:80/
  ➜  Network: http://192.168.56.1:80/
  ➜  Network: http://192.168.56.2:80/
  ➜  Network: http://169.254.241.237:80/
  ➜  Network: http://192.168.137.1:80/
  ➜  Network: http://192.168.63.23:80/
  ➜  Network: http://192.168.197.1:80/
  ➜  Network: http://192.168.222.1:80/
  ➜  press h + enter to show help
```

## stop nginx in wsl if port 80 is already in use
```bash
ubuntu@ub24:~$ sudo systemctl status nginx
● nginx.service - A high performance web server and a reverse proxy server
     Loaded: loaded (/usr/lib/systemd/system/nginx.service; enabled; preset: enabled)
     Active: active (running) since Tue 2026-10-20 10:02:19 AWST; 2h 56min ago
       Docs: man:nginx(8)
    Process: 498 ExecStartPre=/usr/sbin/nginx -t -q -g daemon on; master_process on; (code=exited, status=0/SUCCESS)
    Process: 503 ExecStart=/usr/sbin/nginx -g daemon on; master_process on; (code=exited, status=0/SUCCESS)
   Main PID: 510 (nginx)
      Tasks: 23 (limit: 18855)
     Memory: 16.8M ()
     CGroup: /system.slice/nginx.service
             ├─510 "nginx: master process /usr/sbin/nginx -g daemon on; master_process on;"
             ├─511 "nginx: worker process"
             ├─512 "nginx: worker process"
             ├─513 "nginx: worker process"
             ├─514 "nginx: worker process"
             ├─515 "nginx: worker process"
             ├─516 "nginx: worker process"
             ├─517 "nginx: worker process"
             ├─518 "nginx: worker process"
             ├─519 "nginx: worker process"
             ├─520 "nginx: worker process"
             ├─522 "nginx: worker process"
             ├─523 "nginx: worker process"
             ├─524 "nginx: worker process"
             ├─525 "nginx: worker process"
             ├─526 "nginx: worker process"
             ├─528 "nginx: worker process"
             ├─530 "nginx: worker process"
             ├─531 "nginx: worker process"
lines 1-29

ubuntu@ub24:~$ sudo systemctl stop nginx && sudo systemctl disable nginx
Synchronizing state of nginx.service with SysV service script with /usr/lib/systemd/systemd-sysv-install.
Executing: /usr/lib/systemd/systemd-sysv-install disable nginx
Removed "/etc/systemd/system/multi-user.target.wants/nginx.service".

ubuntu@ub24:~$ sudo systemctl status nginx
○ nginx.service - A high performance web server and a reverse proxy server
     Loaded: loaded (/usr/lib/systemd/system/nginx.service; disabled; preset: enabled)
     Active: inactive (dead)
       Docs: man:nginx(8)

Oct 20 12:58:55 ub24 systemd[1]: Stopping nginx.service - A high performance web server and a reverse proxy server...
Oct 20 12:58:55 ub24 systemd[1]: nginx.service: Deactivated successfully.
Oct 20 12:58:55 ub24 systemd[1]: Stopped nginx.service - A high performance web server and a reverse proxy server.
```

