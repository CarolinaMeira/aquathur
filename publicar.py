"""Gera app/ (o que o aplicativo baixa) e android/assets a partir de web/index.html. Rode antes de cada commit."""
import base64,hashlib,re,os,shutil,urllib.request
os.chdir(os.path.dirname(os.path.abspath(__file__)));A='android/assets'
s=open('web/index.html').read();foto='aquario-real.jpg';os.makedirs(A,exist_ok=True)
for x in os.listdir(A):
    if x.endswith('.woff2'):os.remove(A+'/'+x)
m=re.search(r'<link rel="stylesheet" href="([^"]+)">',s)
UA={'User-Agent':'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36'}
css=urllib.request.urlopen(urllib.request.Request(m[1].replace('&amp;','&'),headers=UA)).read().decode();out='';seen={}
for sub,blk in re.findall(r'/\* ([\w-]+) \*/\s*(@font-face \{.*?\})',css,re.S):
    if sub not in('latin','latin-ext'):continue
    u=re.search(r'url\((.*?)\)',blk)[1]
    if u not in seen:
        seen[u]='data:font/woff2;base64,'+base64.b64encode(urllib.request.urlopen(u).read()).decode()
    out+=blk.replace(u,seen[u])+'\n'
assert seen
if os.path.exists(A+'/fontes.css'):os.remove(A+'/fontes.css')
def r(a,b):
    global s
    assert s.count(a)==1,a;s=s.replace(a,b)
r(m[0],'<style>'+out+'</style>')
s=s.replace('href="#conversa"','href="https://claude.ai/artifact/3acWZ8r8zJ4RwFvKV96hRT#conversa"')
r("await navigator.clipboard.writeText($('bk').value)","self.Celular?self.Celular.copiar($('bk').value):await navigator.clipboard.writeText($('bk').value)")
s=s.replace('neste navegador','neste aplicativo').replace('Este navegador','Este celular')
b=s.encode();open(A+'/index.html','wb').write(b);os.makedirs('app',exist_ok=True)
try:v,h=open('app/versao.txt').read().split();v=int(v)
except FileNotFoundError:v,h=3,''
n=hashlib.sha256(b).hexdigest()
if n!=h:v+=1
open('app/index.html','wb').write(b);open('app/versao.txt','w').write(f'{v} {n}\n')
if os.path.exists(foto):shutil.copy(foto,A)
print('versao',v)
