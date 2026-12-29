"""Package the original Twemoji PNGs. Takes a local v17.0.3 release tarball."""
import hashlib
from pathlib import Path
import re
import sys
import tarfile
import zipfile

archive = Path(sys.argv[1])
if hashlib.sha256(archive.read_bytes()).hexdigest() != 'a0855654b633045ae2337537e77f1bb4361162f7fcd910e613eaab1d6d9c5fca':
    sys.exit('Expected https://codeload.github.com/jdecked/twemoji/tar.gz/refs/tags/v17.0.3')
destination = Path(__file__).resolve().parents[1] / 'src/main/twemoji-17.0.3.zip'
with tarfile.open(archive) as source, zipfile.ZipFile(destination, 'w') as bundle:
    for member in source:
        if not re.fullmatch(r'twemoji-17\.0\.3/(assets/72x72/[a-f0-9-]+\.png|LICENSE-GRAPHICS)', member.name):
            continue
        bundle.writestr(zipfile.ZipInfo(member.name.split('/')[-1]), source.extractfile(member).read())
    print(len(bundle.namelist()) - 1, 'Twemoji PNGs')
