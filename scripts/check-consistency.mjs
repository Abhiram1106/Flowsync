import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const failures=[];
function walk(directory){return fs.readdirSync(directory,{withFileTypes:true}).flatMap(entry=>entry.isDirectory()?walk(path.join(directory,entry.name)):[path.join(directory,entry.name)]);}
const sources=walk(path.join(root,'frontend/src')).filter(p=>/\.(ts|tsx)$/.test(p));
for(const file of sources){
  const text=fs.readFileSync(file,'utf8');
  for(const match of text.matchAll(/(?:from\s+|import\s*\()(['"])(\.[^'"]+)\1/g)){
    const base=path.resolve(path.dirname(file),match[2]);
    if(!['','.ts','.tsx','.d.ts','/index.ts','/index.tsx'].some(s=>fs.existsSync(base+s)))failures.push('Unresolved import: '+path.relative(root,file)+' -> '+match[2]);
  }
  if(!file.includes(path.sep+'test'+path.sep)&&/\b(TODO|FIXME)\b|from\s+['"]msw/.test(text))failures.push('Production shortcut/test import: '+file);
}
const envText=fs.readFileSync(path.join(root,'frontend/.env.example'),'utf8');
const config=fs.readFileSync(path.join(root,'frontend/src/config/env.ts'),'utf8');
for(const [,name] of config.matchAll(/import.meta.env.(VITE_\w+)/g))if(!envText.includes(name+'='))failures.push('Undocumented environment: '+name);
const pkg=JSON.parse(fs.readFileSync(path.join(root,'frontend/package.json'),'utf8'));
const lock=JSON.parse(fs.readFileSync(path.join(root,'frontend/package-lock.json'),'utf8'));
for(const section of ['dependencies','devDependencies'])for(const [name,version] of Object.entries(pkg[section])){
  if(!/^\d+\.\d+\.\d+/.test(version))failures.push('Unpinned dependency: '+name);
  if(lock.packages[''][section][name]!==version)failures.push('Lockfile mismatch: '+name);
}
const java=walk(path.join(root,'backend/src/main/java')).filter(p=>p.endsWith('.java'));
for(const file of java){const text=fs.readFileSync(file,'utf8');const name=text.match(/package\s+([\w.]+);/)?.[1];if(!name||!file.endsWith(name.replaceAll('.',path.sep)+path.sep+path.basename(file)))failures.push('Java package mismatch: '+file);}
if(failures.length){console.error(failures.join('\n'));process.exit(1);}
console.log('PASS: '+sources.length+' frontend source files; '+java.length+' Java package paths; relative imports; environment declarations; exact lockfile pins.');
console.log('This static check does not replace TypeScript, Maven, integration tests, database explain plans or security review.');
