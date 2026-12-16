# JScan2052
JScan2052 is a configurable Java control program for the Radio Shack PRO-2052 scanner and Uniden Bearcat models that it is cloned from. It offers normal front panel controls, backup and restore, frequency search, and channel monitoring. The code hasn't been touched in years, and the original hardware that it was written for is now obsolete, but this repository is kept around for nostalgia and learning.

### Credits:
Tons of credit goes to Sourceforge user [Litschi_Vienna](https://sourceforge.net/u/litschi_vienna/profile/) for taking a cobbled together mess of code and refactoring it using MVC style, making the serial library configuration and deployment much better, and a whole host of other things.

Version 0.4 brings it back to life on current Java and macOS: jSerialComm replaces javax.comm/RXTX, the serial layer no longer loses or misroutes lines, and the MVC split Litschi started is finished. See `changes.txt`.

## Build and run

Requires JDK 25+ and Maven.

```
mvn package
java -jar target/jscan2052.jar
```

The jar bundles jSerialComm. On first run it tries `/dev/cu.usbserial`; choose your adapter in Preferences (the app menu on macOS, File elsewhere). On macOS pick the `/dev/cu.*` device, not `/dev/tty.*`. Set the bit rate to match the scanner (hold REMOTE while powering on to see or change it). The scanner is fixed at 8N1 with no flow control.

## Testing without a scanner

`tools/fake2052.py` emulates the scanner on a pseudo-terminal, so the real serial path can be exercised:

```
socat -d -d pty,raw,echo=0,link=/tmp/scanner pty,raw,echo=0,link=/tmp/app &
python3 tools/fake2052.py "$(readlink /tmp/scanner)" /tmp/wire.log &
# In Preferences, set the port to the device /tmp/app points to (readlink /tmp/app).
```

`/tmp/wire.log` records every command and response.

## Design

```
net.sf.jscan2052
  model.scan2052   PRO-2052 specifics
    SerialLink / JSerialCommLink   line-oriented port, one reader thread
    ScannerConnection              one request at a time; "+"/"-" always go to the listener, never answer a request
    Device2052                     typed commands (KEY, SB, MA, PM, LL/LU, QUN/QUF), errors become exceptions
    Key, Bank, Frequency, ChannelRecord
    TrafficMonitor                 squelch events: log the channel, or capture limit-search hits
    BackupService                  backup/restore, file format unchanged since 2007
  model            ScannerState (observable), ActivityLog, AppSettings
  controller       ScannerController: user actions in, commands out, all I/O on one background thread
  ui               Swing views; they observe the model and call the controller, nothing else
```

Threading rule: views and model live on the Swing event thread; every scanner round trip runs on the controller's single I/O thread; results come back to the model via `invokeLater`.

## Protocol sources

Command syntax is from the PRO-2052 owner's manual, PC control section, pp.46-51. The manual does not document responses. The response formats used here (`C### F######## ...`, `OK`, `ERR`, `NG`, `ORER`, `+`/`-`, `ON` for search-skip writes) come from the original code, which ran against real hardware, and have not been re-verified on a scanner since 2007.

Search logging uses channel 999 as scratch space and overwrites it.

The protocol has no request ids. After a command times out, the next command waits one more timeout (1.5 s) so a late reply is discarded rather than taken as its answer; a reply later than that can still be misattributed.

## License

GNU General Public License, version 2 or (at your option) any later version. See `LICENSE`.

## Screenshots

### Front Panel
![Front Panel](screenshots/main.png)

### Frequency Logger
![Frequency Logger](screenshots/frequency-logger.png)

### Backup and Restore
![Backup and Restore](screenshots/backup.png)

Screenshots of 0.3.4 are in `screenshots/0.3.4/`.
