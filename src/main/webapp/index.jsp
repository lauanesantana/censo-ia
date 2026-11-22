<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="true" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Censo IA</title>
    <link rel="icon" type="image/png" href="<%= request.getContextPath() %>/imagens/icone.png">

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Bebas+Neue&family=Inter:wght@400;500;600&display=swap">

    <style>
        :root {
            --fundo: #f6fff8;
            --sup: #eaf4f4;
            --sup2: #cce3de;
            --linha: rgba(31, 46, 39, 0.14);
            --texto: #1b2b24;
            --suave: #4a6358;
            --ouro: #6b9080;       /* Destaque principal */
            --frio: #a4c3b2;       /* Destaque secundário */
            --sobre: #f6fff8;      /* Texto sobre cor principal */
            --brilho: rgba(107, 144, 128, 0.28);
            --erro: #c0392b;
        }

        * {
            box-sizing: border-box;
        }

        html {
            scroll-behavior: smooth;
        }

        body {
            margin: 0;
            background: var(--fundo);
            color: var(--texto);
            font: 16px/1.55 Inter, system-ui, sans-serif;
        }

        a {
            color: inherit;
        }

        :focus-visible {
            outline: 2px solid var(--ouro);
            outline-offset: 3px;
        }

        .titulo {
            font-family: "Bebas Neue", Impact, sans-serif;
            font-weight: 400;
            letter-spacing: 0.01em;
            line-height: 0.95;
            margin: 0;
        }

        .sr {
            position: absolute;
            width: 1px;
            height: 1px;
            overflow: hidden;
            clip: rect(0 0 0 0);
        }

        .topo {
            position: fixed;
            inset: 0 0 auto 0;
            z-index: 20;
            display: flex;
            align-items: center;
            gap: 20px;
            padding: 12px 28px;
            background: rgba(246, 255, 248, 0.88);
            backdrop-filter: blur(10px);
            border-bottom: 1px solid var(--linha);
        }

        .marca {
            font-size: 28px;
            text-decoration: none;
            color: var(--ouro);
        }

        .topo nav {
            display: flex;
            gap: 4px;
        }

        .topo nav a {
            text-decoration: none;
            color: var(--suave);
            padding: 8px 12px;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 500;
            transition: background 0.2s, color 0.2s;
        }

        .topo nav a:hover {
            color: var(--texto);
            background: var(--sup);
        }

        .topo .direita {
            margin-left: auto;
        }

        .btn {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font: 600 15px Inter, sans-serif;
            padding: 12px 22px;
            border-radius: 999px;
            border: 1px solid var(--linha);
            background: var(--fundo);
            color: var(--texto);
            cursor: pointer;
            text-decoration: none;
            transition: border-color 0.2s, background 0.2s;
        }

        .btn:hover {
            border-color: var(--ouro);
            background: var(--sup);
        }

        .btn.ouro {
            background: var(--ouro);
            border-color: var(--ouro);
            color: var(--sobre);
        }

        .btn.ouro:hover {
            filter: brightness(0.95);
        }

        .abertura {
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            text-align: center;
            padding: 110px 24px 60px;
            gap: 18px;
            background: radial-gradient(ellipse at 50% 38%, var(--sup2) 0%, var(--fundo) 68%);
        }

        .gigante {
            font-size: clamp(150px, 24vw, 330px);
            color: var(--ouro);
            text-shadow: 0 12px 45px var(--brilho);
        }

        .frase {
            margin: 0;
            max-width: 760px;
            font-size: clamp(22px, 2.5vw, 32px);
            font-weight: 400;
            line-height: 1.3;
        }

        .apoio {
            margin: 0;
            max-width: 640px;
            color: var(--suave);
        }

        .acoes {
            display: flex;
            flex-wrap: wrap;
            gap: 12px;
            justify-content: center;
            margin-top: 14px;
        }

        .aviso {
            max-width: 640px;
            margin: 0;
            padding: 12px 16px;
            border: 1px solid var(--erro);
            background: rgba(192, 57, 43, 0.08);
            border-radius: 12px;
            color: var(--erro);
            font-size: 14px;
        }

        .painel {
            max-width: 1180px;
            margin: 0 auto;
            padding: 90px 28px 40px;
            display: flex;
            flex-direction: column;
            gap: 70px;
        }

        .painel h2 {
            font-size: clamp(40px, 5vw, 64px);
        }

        .sub {
            margin: 10px 0 0;
            color: var(--suave);
            max-width: 640px;
        }

        .kpis {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 14px;
            margin-top: 26px;
        }

        .kpi {
            background: var(--sup);
            border: 1px solid var(--linha);
            border-radius: 14px;
            padding: 18px;
        }

        .kpi .v {
            font-size: 52px;
            color: var(--ouro);
        }

        .kpi .n {
            color: var(--suave);
            font-size: 14px;
        }

        .barras {
            display: flex;
            flex-direction: column;
            gap: 14px;
            margin-top: 26px;
            max-width: 820px;
        }

        .barra .topo-b {
            display: flex;
            justify-content: space-between;
            gap: 12px;
            font-size: 15px;
            margin-bottom: 5px;
        }

        .barra .topo-b span:last-child {
            font-weight: 600;
        }

        .barra small {
            color: var(--suave);
        }

        .trilho {
            height: 12px;
            border-radius: 6px;
            background: var(--sup2);
            overflow: hidden;
        }

        .trilho div {
            height: 100%;
            width: 0;
            border-radius: 6px;
            background: var(--ouro);
            transition: width 1.2s ease-out;
        }

        .barras.frio .trilho div {
            background: var(--frio);
        }

        .duo {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
            gap: 14px;
            margin-top: 26px;
        }

        .cartao {
            background: var(--sup);
            border: 1px solid var(--linha);
            border-radius: 14px;
            padding: 22px;
        }

        .cartao .v {
            font-size: 56px;
            color: var(--ouro);
        }

        .cartao.frio .v {
            color: var(--suave);
        }

        .cartao p {
            margin: 6px 0 0;
            color: var(--suave);
        }

        footer {
            text-align: center;
            color: var(--suave);
            font-size: 13px;
            padding: 20px 24px 120px;
        }

        .chamar {
            position: fixed;
            right: 24px;
            bottom: 24px;
            z-index: 30;
            box-shadow: 0 12px 32px -8px var(--brilho);
        }

        .gaveta {
            position: fixed;
            top: 0;
            right: 0;
            bottom: 0;
            z-index: 40;
            width: min(460px, 100vw);
            background: var(--fundo);
            border-left: 1px solid var(--linha);
            box-shadow: -10px 0 30px rgba(27, 43, 36, 0.08);
            display: flex;
            flex-direction: column;
            transform: translateX(105%);
            transition: transform 0.4s cubic-bezier(0.2, 0.7, 0.2, 1);
        }

        .gaveta.aberta {
            transform: none;
        }

        .gaveta header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 16px 18px;
            background: var(--sup);
            border-bottom: 1px solid var(--linha);
        }

        .gaveta header b {
            font-size: 17px;
        }

        .fechar {
            width: 44px;
            height: 44px;
            border: 0;
            border-radius: 10px;
            background: transparent;
            color: var(--texto);
            font-size: 22px;
            cursor: pointer;
        }

        .fechar:hover {
            background: var(--sup2);
        }

        .conversa {
            flex: 1;
            overflow-y: auto;
            padding: 18px;
            display: flex;
            flex-direction: column;
            gap: 12px;
        }

        .eu {
            align-self: flex-end;
            max-width: 86%;
            background: var(--ouro);
            color: var(--sobre);
            padding: 10px 14px;
            border-radius: 16px 16px 4px 16px;
            font-size: 15px;
        }

        .ia .corpo {
            background: var(--sup);
            border: 1px solid var(--linha);
            border-radius: 4px 16px 16px 16px;
            padding: 13px;
            display: flex;
            flex-direction: column;
            gap: 10px;
            font-size: 15px;
        }

        .pensando {
            color: var(--suave);
        }

        .erro {
            color: var(--erro);
        }

        .tabela {
            overflow: auto;
            max-height: 280px;
            background: var(--fundo);
            border-radius: 8px;
            border: 1px solid var(--linha);
        }

        .tabela table {
            border-collapse: collapse;
            width: 100%;
            font-size: 13px;
        }

        .tabela th {
            position: sticky;
            top: 0;
            background: var(--sup2);
            text-align: left;
            padding: 7px 8px;
            border-bottom: 1px solid var(--linha);
            color: var(--texto);
            white-space: nowrap;
        }

        .tabela td {
            padding: 7px 8px;
            border-bottom: 1px solid var(--linha);
        }

        .tabela td.num {
            text-align: right;
            white-space: nowrap;
        }

        details summary {
            cursor: pointer;
            font-size: 13px;
            font-weight: 600;
            color: var(--ouro);
        }

        pre {
            margin: 8px 0 0;
            font: 12px/1.5 ui-monospace, Consolas, monospace;
            background: var(--sup2);
            color: var(--texto);
            padding: 12px;
            border-radius: 10px;
            white-space: pre-wrap;
            word-break: break-word;
        }

        .rodape-chat {
            padding: 12px 18px 18px;
            background: var(--sup);
            border-top: 1px solid var(--linha);
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .sugestoes {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
        }

        .sugestoes button {
            font: 12.5px Inter, sans-serif;
            padding: 7px 11px;
            border-radius: 999px;
            border: 1px solid var(--linha);
            background: var(--fundo);
            color: var(--texto);
            cursor: pointer;
            text-align: left;
            transition: border-color 0.2s, background 0.2s;
        }

        .sugestoes button:hover {
            border-color: var(--ouro);
            background: var(--sup2);
        }

        .entrada {
            display: flex;
            gap: 8px;
        }

        .entrada input {
            flex: 1;
            min-width: 0;
            font: 15px Inter, sans-serif;
            padding: 13px 14px;
            border-radius: 12px;
            border: 1px solid var(--linha);
            background: var(--fundo);
            color: var(--texto);
        }

        .entrada button {
            border: 0;
            border-radius: 12px;
            padding: 0 18px;
            font: 600 15px Inter, sans-serif;
            background: var(--ouro);
            color: var(--sobre);
            cursor: pointer;
        }

        @media (max-width: 760px) {
            .topo nav {
                display: none;
            }
            .topo {
                padding: 10px 16px;
            }
            .painel {
                padding: 70px 18px 30px;
                gap: 56px;
            }
        }

        @media (prefers-reduced-motion: reduce) {
            * {
                transition: none !important;
                scroll-behavior: auto !important;
            }
        }
    </style>
</head>
<body>
    <header class="topo">
        <a class="marca titulo" href="#">Censo IA</a>
        <nav aria-label="Seções">
            <a href="#panorama">Panorama</a>
            <a href="#renda">Renda e acesso</a>
            <a href="#regioes">Regiões</a>
        </nav>
        <div class="direita">
            <button class="btn" type="button" data-abrir>Perguntar à IA</button>
        </div>
    </header>

    <main>
        <section class="abertura" aria-labelledby="pctSem">
            <h1 class="titulo gigante" id="pctSem">…</h1>
            <p class="frase">dos municípios brasileiros não têm nenhum curso superior público.</p>
            <p class="apoio" id="apoio">Carregando os dados do Oracle…</p>
            <p class="aviso" id="aviso" hidden></p>

            <div class="acoes">
                <a class="btn ouro" href="#panorama">Ver o panorama</a>
                <button class="btn" type="button" data-abrir>Perguntar à IA</button>
            </div>
        </section>

        <div class="painel">
            <section id="panorama">
                <h2 class="titulo">Ingressantes em cursos públicos</h2>
                <p class="sub" id="subAno"></p>
                <div class="kpis" id="kpis"></div>
            </section>

            <section id="renda">
                <h2 class="titulo">Renda e acesso</h2>
                <p class="sub" id="textoFaixas"></p>
                <div class="barras" id="faixas"></div>
            </section>

            <section id="regioes">
                <h2 class="titulo">Para onde vão os ingressantes</h2>
                <p class="sub" id="textoRegioes"></p>
                <div class="barras frio" id="regs"></div>
            </section>
        </div>
    </main>

    <footer>
        Projeto de Banco de Dados 2 · dados do IBGE e do INEP · consultas feitas apenas em views do Oracle
    </footer>

    <button class="btn ouro chamar" type="button" data-abrir>Perguntar à IA</button>

    
    <aside class="gaveta" id="gaveta" aria-hidden="true" aria-label="Agente CensoIA">
        <header>
            <b>Agente CensoIA</b>
            <button class="fechar" id="fechar" type="button" aria-label="Fechar chat">×</button>
        </header>

        <div class="conversa" id="conversa">
            <div class="ia">
                <div class="corpo">
                    Pergunte em português sobre renda municipal e ensino superior público. Eu escrevo o SQL, consulto o Oracle e explico o resultado.
                </div>
            </div>
        </div>

        <div class="rodape-chat">
            <div class="sugestoes">
                <button type="button">Quantos ingressantes cada região teve?</button>
                <button type="button">Quais as 5 áreas com mais candidatos por vaga?</button>
                <button type="button">Quais os 10 municípios com maior PIB per capita?</button>
                <button type="button">Quais estados têm mais municípios sem curso superior público?</button>
            </div>

            <form class="entrada" id="form">
                <label class="sr" for="pergunta">Sua pergunta</label>
                <input id="pergunta" autocomplete="off" placeholder="Pergunte em português…">
                <button type="submit">Enviar</button>
            </form>
        </div>
    </aside>


    <script>
        const API = "<%= request.getContextPath() %>/api";
        const $ = id => document.getElementById(id);

        const f0 = n => Math.round(n).toLocaleString("pt-BR");
        const f1 = n => n.toLocaleString("pt-BR", { maximumFractionDigits: 1 });
        const f2 = n => n.toLocaleString("pt-BR", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
        const reais = n => `R$ ${f0(n)}`;

        const seg = t => {
            const d = document.createElement("div");
            d.textContent = t == null ? "" : t;
            return d.innerHTML;
        };


        function contar(el, alvo) {
            if (matchMedia("(prefers-reduced-motion: reduce)").matches) {
                el.textContent = alvo;
                return;
            }
            const t0 = performance.now();
            (function passo(t) {
                const k = Math.min(1, (t - t0) / 1600);
                el.textContent = Math.round(alvo * (1 - Math.pow(1 - k, 3)));
                if (k < 1) requestAnimationFrame(passo);
            })(t0);
        }

        function barra(rotulo, detalhe, valor, pct) {
            const subDetalhe = detalhe ? ` <small>${seg(detalhe)}</small>` : "";
            return `
                <div class="barra">
                    <div class="topo-b">
                        <span>${seg(rotulo)}${subDetalhe}</span>
                        <span>${valor}</span>
                    </div>
                    <div class="trilho">
                        <div data-w="${pct}%"></div>
                    </div>
                </div>`;
        }

        function animarBarras() {
            setTimeout(() => {
                document.querySelectorAll(".trilho div").forEach(b => {
                    b.style.width = b.dataset.w;
                });
            }, 150);
        }


        async function carregar() {
            try {
                const r = await fetch(`${API}/descobertas`);
                const d = await r.json();
                if (!r.ok || d.erro) throw new Error(d.erro || `HTTP ${r.status}`);
                montar(d);
            } catch (e) {
                $("pctSem").textContent = "—";
                $("apoio").hidden = true;
                $("aviso").hidden = false;
                $("aviso").textContent = `Não foi possível carregar os dados (${e.message}). Confira se o Tomcat e o Oracle estão no ar e abra ${API}/descobertas para ver o erro.`;
            }
        }

        function montar(d) {
            contar($("pctSem"), Math.round(100 * d.municipiosSemOferta / d.totalMunicipios));
            $("pctSem").insertAdjacentText("beforeend", "%");
            $("apoio").textContent = `${f0(d.municipiosSemOferta)} de ${f0(d.totalMunicipios)} municípios não oferecem nenhuma graduação pública, e ${f1(d.pctPopulacaoSemOferta)}% da população mora neles.`;
            $("subAno").textContent = `Dados de ${d.ano}, somando todos os cursos de instituições federais, estaduais e municipais.`;

            const listaKpis = [
                [f0(d.ingressantes), "ingressantes"],
                [f0(d.vagas), "vagas oferecidas"],
                [f2(d.concorrencia), "candidatos por vaga"],
                [`${f1(d.pctEscPublica)}%`, "vieram de escola pública"]
            ];
            $("kpis").innerHTML = listaKpis.map(k => `
                <div class="kpi">
                    <div class="v titulo">${k[0]}</div>
                    <div class="n">${k[1]}</div>
                </div>`).join("");

            const fx = d.faixasRenda;
            const max = Math.max(...fx.map(x => x.vagasPorMilHab));
            const pico = fx.reduce((a, b) => b.vagasPorMilHab > a.vagasPorMilHab ? b : a);

            $("textoFaixas").textContent = `Vagas por mil habitantes, com os municípios divididos em 5 faixas de PIB per capita. Na faixa 1 (menor renda) são ${f2(fx[0].vagasPorMilHab)}; o pico está na faixa ${pico.faixa}, com ${f2(pico.vagasPorMilHab)}.`;
            $("faixas").innerHTML = fx.map(x =>
                barra(`Faixa ${x.faixa}`, `PIB per capita até ${reais(x.pibMax)}`, f2(x.vagasPorMilHab), Math.round(100 * x.vagasPorMilHab / max))
            ).join("");

            const rg = d.regioes;
            const maxR = Math.max(...rg.map(x => x.ingressantes));

            $("textoRegioes").textContent = `${rg[0].nome} recebe ${Math.round(100 * rg[0].ingressantes / d.ingressantes)}% de todos os ingressantes; ${rg[rg.length - 1].nome} recebe ${Math.round(100 * rg[rg.length - 1].ingressantes / d.ingressantes)}%.`;
            $("regs").innerHTML = rg.map(x =>
                barra(x.nome, "", f0(x.ingressantes), Math.round(100 * x.ingressantes / maxR))
            ).join("");

            animarBarras();
        }


        const gaveta = $("gaveta");
        const conversa = $("conversa");
        const campo = $("pergunta");

        function abrir() {
            gaveta.classList.add("aberta");
            gaveta.setAttribute("aria-hidden", "false");
            setTimeout(() => campo.focus(), 300);
        }

        function fechar() {
            gaveta.classList.remove("aberta");
            gaveta.setAttribute("aria-hidden", "true");
        }

        document.querySelectorAll("[data-abrir]").forEach(b => b.addEventListener("click", abrir));
        $("fechar").addEventListener("click", fechar);
        document.addEventListener("keydown", e => {
            if (e.key === "Escape") fechar();
        });

        const ehNumero = t => /^-?[\d.]+(,\d+)?$/.test(t);

        function adicionar(html) {
            conversa.insertAdjacentHTML("beforeend", html);
            conversa.scrollTop = conversa.scrollHeight;
        }

        function resposta(d) {
            let h = "";
            if (d.erro) h += `<div class="erro">${seg(d.erro)}</div>`;
            if (d.insight) h += `<div>${seg(d.insight)}</div>`;

            if (d.colunas && d.colunas.length) {
                const ths = d.colunas.map(c => `<th>${seg(c)}</th>`).join("");
                const trs = d.linhas.map(l => {
                    const tds = l.map(v => `<td class="${ehNumero(v) ? "num" : ""}">${seg(v)}</td>`).join("");
                    return `<tr>${tds}</tr>`;
                }).join("");

                h += `
                    <div class="tabela">
                        <table>
                            <thead><tr>${ths}</tr></thead>
                            <tbody>${trs}</tbody>
                        </table>
                    </div>`;
            }

            if (d.sql) {
                h += `
                    <details>
                        <summary>Ver o SQL gerado</summary>
                        <pre>${seg(d.sql)}</pre>
                    </details>`;
            }

            return h || "Sem resposta.";
        }

        async function perguntar(texto) {
            texto = texto.trim();
            if (!texto) return;

            adicionar(`<div class="eu">${seg(texto)}</div>`);
            const id = `p${Date.now()}`;
            adicionar(`<div class="ia" id="${id}"><div class="corpo"><span class="pensando">Gerando o SQL e consultando o Oracle…</span></div></div>`);

            let h;
            try {
                const r = await fetch(`${API}/agente`, {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ pergunta: texto })
                });
                const dados = await r.json();
                if (!r.ok || dados.erro) {
                    throw new Error(dados.erro || `HTTP ${r.status}`);
                }
                h = resposta(dados);
            } catch (e) {
                h = `<div class="erro">${seg(e.message)}</div>`;
            }

            document.querySelector(`#${id} .corpo`).innerHTML = h;
            conversa.scrollTop = conversa.scrollHeight;
        }

        $("form").addEventListener("submit", e => {
            e.preventDefault();
            const t = campo.value;
            campo.value = "";
            perguntar(t);
        });

        document.querySelectorAll(".sugestoes button").forEach(b => {
            b.addEventListener("click", () => perguntar(b.textContent));
        });

        carregar();
    </script>
</body>
</html>