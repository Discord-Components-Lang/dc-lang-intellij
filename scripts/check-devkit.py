"""Check descriptor elements against Plugin DevKit's bundled SDK reference."""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZipFile

with ZipFile(Path(sys.argv[1]) / 'lib/modules/intellij.devkit.core.jar') as jar:
    schema = jar.read('documentation/plugin-descriptor.yaml').decode()
tags = set(re.findall(r'^            name: ([\w-]+)$', schema, re.M))
for path in ('build/resources/main/META-INF/plugin.xml', 'src/main/resources/META-INF/dc-jcef.xml'):
    root = ET.parse(path).getroot()
    assert root.tag == 'idea-plugin'
    unknown = {e.tag for e in root} - tags
    if unknown:
        sys.exit(f'{path}: unknown DevKit elements {unknown}')
    print(f'{path}: top-level tags recognized by Plugin DevKit')
