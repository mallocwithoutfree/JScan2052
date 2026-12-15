"""Minimal PRO-2052 emulator on a pty, for end-to-end testing of JScan2052.

Answers the commands JScan2052 sends with the response formats the 2007 code
expected, and emits a single "+"/"-" squelch event after search logging starts.
"""
import os
import sys
import threading
import time

path = sys.argv[1]
fd = os.open(path, os.O_RDWR | os.O_NOCTTY)
mem = {n: "00000000" for n in range(1000)}
mem[1] = "04625000"
mem[42] = "01550000"
state = {"squelch_mon": False, "searching": False, "hit_sent": False}
log = open(sys.argv[2], "w", buffering=1)


def send(line):
    log.write(f"<- {line}\n")
    os.write(fd, (line + "\r").encode("ascii"))


def squelch_hit():
    time.sleep(0.4)
    send("+")
    time.sleep(0.3)
    send("-")


def answer(cmd):
    if cmd.startswith("KEY"):
        if cmd == "KEY04" and state["searching"]:
            mem[999] = "04512500"
        if cmd == "KEY09":
            state["searching"] = True
        if cmd == "KEY01":
            state["searching"] = False
        return "OK"
    if cmd.startswith("SB "):
        return "OK"
    if cmd in ("QUN", "QUF"):
        state["squelch_mon"] = cmd == "QUN"
        if cmd == "QUN" and state["searching"] and not state["hit_sent"]:
            state["hit_sent"] = True
            threading.Thread(target=squelch_hit, daemon=True).start()
        return "OK"
    if cmd == "MA":
        return f"C042 F{mem[42]}"
    if cmd.startswith("MA") and len(cmd) == 5:
        n = int(cmd[2:])
        return f"C{n:03d} F{mem[n]}"
    if cmd.startswith("PM") and len(cmd) == 5:
        n = int(cmd[2:])
        return f"C{n:03d} F{mem[n]}"
    if cmd.startswith("PM") and len(cmd) == 14:
        n = int(cmd[2:5])
        mem[n] = cmd[6:14]
        return f"C{n:03d} F{mem[n]}"
    if cmd.startswith("LL") or cmd.startswith("LU"):
        return "OK"
    if cmd.startswith("SS") and len(cmd) == 4:
        return "SS01625000" if cmd == "SS00" else "SS00000000"
    if cmd.startswith("SS") and len(cmd) == 10:
        return "ON"
    if cmd.startswith("PC "):
        return f"PC {cmd[3]}{'001' if len(cmd) == 4 else cmd[4:]}"
    return "ERR"


buf = b""
while True:
    chunk = os.read(fd, 256)
    if not chunk:
        break
    buf += chunk
    while b"\r" in buf:
        raw, buf = buf.split(b"\r", 1)
        cmd = raw.decode("ascii").strip()
        if cmd:
            log.write(f"-> {cmd}\n")
            send(answer(cmd))
