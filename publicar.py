"""Gera app/ (o que o aplicativo baixa) e android/assets a partir de web/index.html. Rode antes de cada commit."""
import base64,hashlib,re,os,shutil,urllib.request
os.chdir(os.path.dirname(os.path.abspath(__file__)));A='android/assets'
s=open('web/index.html').read();
import json;cr=json.load(open('web/fotos/creditos.json'));ft={k:'data:image/webp;base64,'+base64.b64encode(open(f'web/fotos/{k}.webp','rb').read()).decode() for k in cr}
s,k=re.subn(r'/\*FOTOS\*/.*?/\*FIM\*/',lambda m:'const FT='+json.dumps(ft)+',FC='+json.dumps(cr,ensure_ascii=False).replace('<','\\u003c')+';',s);assert k==1
from PIL import Image;import glob
b6=lambda x:'data:image/webp;base64,'+base64.b64encode(open(x,'rb').read()).decode()
re_={d:{os.path.basename(x)[:-5]:[*Image.open(x).size,b6(x)] for x in sorted(glob.glob(f'web/real/{d}/*.webp'))} for d in('pecas','peixes','fundos')};re_['areia']=''
re_['pecas']={};re_['peixes']={} # aquario em desenho; so as paisagens sao fotos (as imagens realistas seguem em web/real)
s,k=re.subn(r'/\*REAL\*/.*?/\*FIMR\*/',lambda m:'const RE='+json.dumps(re_)+';',s);assert k==1
os.makedirs('android/out',exist_ok=True);
BAU=lambda t:t.replace('src="aquario-real.jpg"','src="data:image/webp;base64,'+base64.b64encode(open('web/bau.webp','rb').read()).decode()+'"') # foto do bau, dentro da pagina para chegar na atualizacao
open('android/out/pagina.html','w').write(BAU(s)) # a mesma pagina, para o link
foto='aquario-real.jpg';os.makedirs(A,exist_ok=True)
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
r("await navigator.clipboard.writeText($('bk').value)","self.Celular?self.Celular.copiar($('bk').value):await navigator.clipboard.writeText($('bk').value)")
s=s.replace('neste navegador','neste aplicativo').replace('Este navegador','Este celular')

def amigos(s):
    """Edicao para dar aos amigos: sem nome, foto nem recado da surpresa."""
    def t(a,b,q=1):
        nonlocal s
        assert s.count(a)==q,(s.count(a),a);s=s.replace(a,b)
    t("let dono='Arthur'","let dono=''");t("??'Arthur'","??''");t("'Como o do Arthur'","'Templo de bambu'")
    s,k=re.subn(r'<img src="aquario-real\.jpg"[^>]*>','',s);assert k==1
    s,k=re.subn(r'const SURPRESA=\{.*?\};','const SURPRESA={titulo:"Você achou o tesouro!",recado:"Dica de ouro: água estável vale mais do que água perfeita. Mude tudo aos poucos."};',s);assert k==1
    t('Montei uma parecida com a do seu aquário.','Comece com esta ou sem nenhuma peça.')
    t('<button id="gm-c" class="q">','<button id="gm-c" class="q" hidden>');s=re.sub(r'https://claude\.ai/artifact/\w+#conversa','#conversa',s)
    s=s.replace('Aquathur-13.apk','Aquathur-amigos-13.apk');t('Aquathur-8.apk','Aquathur-amigos-13.apk')
    for x in('Arthur','aquario-real','claude.ai','bebê'):assert x not in s.replace('Aquathur',''),x
    return s
ED={'app':BAU(s),'amigos':amigos(s)};H={k:hashlib.sha256(v.encode()).hexdigest() for k,v in ED.items()}
def atual(k):
    try:a,b=open(k+'/versao.txt').read().split();return int(a),b
    except FileNotFoundError:return 0,''
v=max(atual(k)[0] for k in ED)
if any(atual(k)[1]!=H[k] for k in ED):v+=1
assert f'Aquathur, versão {v}<' in s,f'troque o numero no fim do menu Mais para {v}'
for k,t in ED.items():
    os.makedirs(k,exist_ok=True);d='android/assets' if k=='app' else 'android/assets-amigos';os.makedirs(d,exist_ok=True)
    for p in(k,d):open(p+'/index.html','wb').write(t.encode())
    open(k+'/versao.txt','w').write(f'{v} {H[k]}\n')
if os.path.exists(foto):shutil.copy(foto,A)
print('versao',v)
