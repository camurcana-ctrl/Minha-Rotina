# Minha Rotina — app Android

App de organização pessoal pensado para TDAH, nas cores da bandeira lésbica.

O que vem neste projeto:

- O app completo: tarefas por prioridade, entregas, "Meu dia", gráficos, bandeira pintada, dias seguidos e vales.
- **Widget** para a tela inicial com as 4 tarefas mais importantes, em ordem.
- **Notificações**: lembretes das entregas (semanal → diário na semana da entrega → a cada 2 horas no dia), "Como foi hoje?" às 20h e a mensagem dos 90 dias.
- **Aviso de versão nova**: quando existir uma versão mais nova no GitHub, aparece no topo das Tarefas "Nova versão do app disponível".

O app começa vazio (sem os dados de exemplo da versão de teste) e guarda tudo só no celular.

---

## Como gerar o APK

Escolha **um** dos caminhos.

### Caminho A — GitHub (pelo navegador, sem instalar nada)

1. Crie uma conta grátis em https://github.com e clique em **New repository**. Dê um nome (ex.: `minha-rotina`), marque **Public** e clique em **Create repository**.
   (Precisa ser público para o app conseguir verificar se há versão nova. Os seus dados — tarefas, dias, sentimentos — **nunca** vão para o GitHub: ficam só no celular. O que fica público é só o código do app.)
2. Na página do repositório, clique em **uploading an existing file**.
3. Descompacte o zip no computador e **arraste todo o conteúdo da pasta `MinhaRotina`** (não a pasta em si, o que está dentro dela) para a página. Clique em **Commit changes**.
4. Confira se a pasta `.github` subiu. Em alguns computadores ela fica escondida. Se não aparecer no repositório:
   - vá na aba **Actions** → **set up a workflow yourself**;
   - apague o que estiver lá, cole o conteúdo do arquivo `.github/workflows/gerar-apk.yml` e clique em **Commit changes**.
5. Abra a aba **Actions**. Vai aparecer "Gerar APK" rodando (leva uns 3 a 5 minutos). Quando ficar com o símbolo verde, está pronto.
6. Volte para a página inicial do repositório. Na lateral direita, em **Releases**, clique na versão mais nova e baixe **MinhaRotina.apk**. Dá para abrir essa página direto no celular e baixar por lá.

Se aparecer um X vermelho, clique nele, copie a mensagem de erro e mande para o Claude.

### Caminho B — Android Studio (no computador)

1. Instale o Android Studio (grátis): https://developer.android.com/studio
2. **File → Open** e escolha a pasta `MinhaRotina`. Espere ele terminar de preparar o projeto (a primeira vez demora).
3. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
4. Quando terminar, clique em **locate** no aviso. O arquivo é `app-debug.apk`.

Observação: pelo Android Studio o app sempre sai como "versão 1" e não tem o aviso de versão nova. Se você usar o GitHub, use **sempre** o GitHub para gerar as versões.

---

## Como instalar no celular

1. Mande o arquivo `.apk` para o celular (WhatsApp para você mesma, Google Drive, cabo USB…).
2. Toque no arquivo. O Android vai pedir para **permitir instalar apps desta fonte**: permita.
3. Abra o app e **permita as notificações** quando ele pedir.

O aviso de "app desconhecido" aparece porque o app não veio da Play Store. É normal para apps feitos em casa.

## Como colocar o widget na tela inicial

1. Abra o app pelo menos uma vez e adicione algumas tarefas.
2. Na tela inicial, **toque e segure num espaço vazio** → **Widgets**.
3. Procure **Minha Rotina**, toque e segure **Minhas tarefas** e arraste para a tela.
4. Dá para aumentar ou diminuir o tamanho segurando o widget.

O widget atualiza sempre que algo muda no app. Tocar nele abre o app.

## Como atualizar o app depois

1. Faça a alteração nos arquivos do repositório no GitHub. Se o Claude te mandar arquivos novos, abra a pasta certa no GitHub, clique em **Add file → Upload files**, arraste os arquivos novos (com o mesmo nome dos antigos) e clique em **Commit changes**.
2. O GitHub gera sozinho uma versão nova (aba **Actions**, uns 3 a 5 minutos), com o número uma unidade maior.
3. Na próxima vez que o app for aberto com internet, aparece no topo das Tarefas: **"Nova versão do app disponível"**.
4. Tocando no aviso, o arquivo novo é baixado. Abra o arquivo e toque em **Atualizar**.

**Os dados continuam lá**: tarefas, entregas, dias, sequência e vales não se perdem na atualização. Mesmo assim, é bom copiar um backup antes (Gráficos → Seus dados).

**Importante:** não apague nem troque o arquivo `app/rotina.keystore`. Ele é a "assinatura" do app. Sem ele, o Android recusa a atualização e seria preciso desinstalar (e perder os dados).

A versão instalada aparece em **Gráficos → Seus dados**.

## Dicas

- Se as notificações não chegarem: Configurações do celular → Apps → Minha Rotina → Bateria → **Sem restrições**. Alguns celulares (Xiaomi, Samsung, Motorola) "dormem" apps que economizam bateria.
- Os dados ficam só no celular. Use **Gráficos → Seus dados → Copiar backup** de vez em quando.
- Sem internet, o app usa a fonte padrão do celular no lugar da fonte arredondada. O resto funciona igual.
