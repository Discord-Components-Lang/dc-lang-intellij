"""Repack the tested JVM plugin with one native binary per supported platform."""
from copy import copy
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

version = next(s.split(' = ')[1] for s in Path('gradle.properties').read_text().splitlines() if s.startswith('version = '))
base = f'Discord Components Lang-{version}.zip'
out = Path('packages')
out.mkdir(exist_ok=True)
with ZipFile(Path('build/distributions') / base) as template:
    for folder in Path('servers').iterdir():
        binary = folder / ('dcl-lsp.exe' if folder.name.startswith('win32') else 'dcl-lsp')
        binary.chmod(0o755)
        package = out / f'dc-lang-intellij-{folder.name}-{version}.zip'
        with ZipFile(package, 'w', compression=ZIP_DEFLATED) as result:
            for entry in template.infolist():
                if entry.filename.endswith('/bin/dcl-lsp'):
                    result.write(binary, 'Discord Components Lang/bin/' + binary.name)
                else:
                    result.writestr(copy(entry), template.read(entry))
        with ZipFile(package) as check:
            assert check.testzip() is None
            assert check.read('Discord Components Lang/bin/' + binary.name) == binary.read_bytes()
