# Ensemble in jfx2web

JavaFX's own demo app, Ensemble, in the browser: https://jfx2web.github.io/ensemble

Its samples are the original Java sources, not one line changed: they are compiled against [jfx2web](https://github.com/jfx2web/jfx2web) instead of OpenJFX, and [TeaVM](https://teavm.org) makes web pages of them. In `pom.xml` that is one dependency.

Everything here is Java: the samples, the page around them, the router, the build and the checks. The HTML is made with [luvml](https://github.com/luvml/luvml), the CSS with [luvs](https://github.com/luvml/luvs).

## How it is made

- Every sample is a program and a page of its own, with only the parts of JavaFX it uses. A sample's page says how large it is.
- The page around them (`src/shell`) knows the names and descriptions of the samples. It loads a sample in a frame when you open it, and fetches it already when you point at its link.
- `src/router` switches pages by their address, so that every sample has a link and the browser's back and forward work. It knows nothing of Ensemble: take it for a program of your own.

```java
var router = new Router();
router.routeProperty().addListener((o, was, now) -> show(now));   // links, back and forward
router.go(Route.of("sample", "charts/bar/chart"));                // ?sample=charts/bar/chart
```

## Build it

You need JDK 25, Maven, a POSIX shell (on Windows, Git Bash), and Chrome for the checks. The samples come from a clone of OpenJFX beside this one; where it is elsewhere, set `ENSEMBLE_SRC` to Ensemble8's `src/samples`.

```sh
git clone --depth 1 https://github.com/openjdk/jfx     # the samples
git clone https://github.com/jfx2web/ensemble
cd ensemble
bash build.sh                     # the site, in target/site; only what changed is compiled again
bash build.sh charts              # compile only the samples whose path matches
bash check.sh Server target/site  # serve it on this machine
bash check.sh Check               # open every sample in Chrome through the page and use it with real mouse and keys
bash check.sh Measure target/site "" "?sample=charts/bar/chart"   # how long pages take on a slow line
```

`samples.txt` holds what is said about single samples, such as why one does not run here.

## Licence

Apache License 2.0 for what is in this repository. The samples and their pictures are not in it: the build takes them from OpenJFX, Copyright (c) 2008, 2016, Oracle and/or its affiliates, under a BSD licence. The licences of a built site are in `NOTICE.txt`. jfx2web is not affiliated with Oracle or OpenJFX.
