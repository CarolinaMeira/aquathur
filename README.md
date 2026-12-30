# Aquathur

App de aquarismo em português: compatibilidade de peixes, diário da água, tarefas, decoração, aquário virtual, avisos e guia de produtos.

- `web/index.html`: a página, que é o que se edita
- `app/`: a versão que o aplicativo baixa sozinho (`versao.txt` traz o número e o sha256)
- `amigos/`: a mesma página sem a surpresa, para dar aos amigos; também se atualiza sozinha
- `web/fotos/`: fotos dos peixes (iNaturalist, CC0 e CC BY 4.0); autores em `creditos.json`
- `android/`: o aplicativo Android

Para publicar uma mudança: edite `web/index.html`, rode `python3 publicar.py` e faça commit e push na `main`.
Só mudanças em `android/` precisam de um APK novo (`bash android/montar.sh app` e `bash android/montar.sh amigos`, com `versionCode` igual ao número de `versao.txt`).

A chave de assinatura (`android/chave.jks`) e a foto do baú não ficam aqui.
