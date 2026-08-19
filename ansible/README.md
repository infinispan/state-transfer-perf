# state-transfer-perf — AWS benchmark harness

Provisions an AWS cluster (one Infinispan node per EC2 instance), deploys the
`embedded-reproducer`, runs a state-transfer benchmark across the three
consistent-hash factories over a real network, and collects the results.

The first instance becomes the **coordinator** (started with `--first`): it
participates as a data node *and* orchestrates the whole scenario over the
JGroups control channel, tearing the cluster down when finished. The remaining
instances are plain **nodes**.

## Prerequisites

- AWS credentials in the environment (`AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY`).
- Ansible collections:

  ```
  ansible-galaxy collection install -r roles/ec2-requirements.yml
  ```

- The reproducer built locally (thin jar + `target/libs`, not an uber-jar):

  ```
  (cd .. && mvn -pl embedded-reproducer -am clean install)
  ```

## 1. Provision

```
ansible-playbook aws-ec2.yml -e operation=create -e region=sa-east-1 -e test_cluster_size=4
```

Creates the security group (SSH locked to your public IP), key pair, and
instances (default `t4g.micro`, AL2023 arm64), then writes
`st_perf_<user>_<region>_inventory.yaml` with the `coordinator` and `nodes`
groups. Instances self-terminate after 2 hours as a cost guard.

`t4g.micro` (1 GiB / 2 vCPU) is for validating the harness plumbing. For real
measurements bump `test_instance_type` (e.g. `c7g.2xlarge`) and enable a
cluster placement group with `-e placement_group_name=st_perf_pg` (burstable
`t*` families do not support placement groups).

## 2. Deploy

```
INV=st_perf_${USER}_sa-east-1_inventory.yaml
ansible-playbook -i $INV deploy.yml -e setup=true   # first time: installs deps
ansible-playbook -i $INV deploy.yml                 # subsequent: uploads artifacts only
```

`setup=true` installs SDKMAN + JDK 25.0.1-open, async-profiler, `perf`, and
`sysstat`. Every deploy wipes the remote `target/` and `bin/` before uploading
so a rebuilt artifact always propagates, and regenerates `hosts.txt` (bare
private IPs) for TCPPING discovery.

## 3. Run

```
ansible-playbook -i $INV run.yml \
  -e ch_factory=history-hinted \
  -e initial_size=3 -e scale_size=4 \
  -e persistence=true -e indexing=true
```

`run.yml` starts every node (coordinator with `--first` + the scenario),
attaches pidstat/mpstat/perf, waits for the coordinator to finish (bounded by
`run_timeout_seconds`, default 360), stops the monitors, and downloads results.

Common knobs (all `-e`): `ch_factory` (`default|sync|history-hinted`),
`initial_size`, `scale_size`, `num_keys`, `read_ratio`, `warmup`, `duration`,
`persistence`, `indexing`, `humongous`, `blob`, `enable_profiling`, `jvm_heap`,
`taskset_cores`.

## 4. Results

Downloaded to `data/<YYYYMMDD>/<HHMM>/<node-dns>/`:

- `reads.csv` / `writes.csv` — per-second throughput with the `stable`/`transfer`
  phase column (coordinator only). Plot with `../embedded-reproducer/bin/plot`.
- `pidstat.log` / `mpstat.log` / `perf-stat.txt` — CPU, memory, context switches.
- `server.log` (under its `<pid>/` subdir) and `node.out`.
- `*.jfr` — async-profiler output when `enable_profiling=true`.

## 5. Tear down

```
ansible-playbook aws-ec2.yml -e operation=delete -e region=sa-east-1
```

Terminates the instances, deletes the security group and key pair, and removes
the local inventory and `.pem`.
