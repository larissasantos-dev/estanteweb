<#include "cabecalho.ftlh">

<#if enviada?? && enviada>
    <p class="sucesso">Sua sugestão foi enviada com sucesso!</p>
</#if>

<h1>Sugestões Recebidas</h1>

<form method="get" action="/sugestoes">
    <label>Cliente: <input type="text" name="nomeCliente" value="${nomeCliente!}"></label>
    <label>Livro: <input type="text" name="livroSugerido" value="${livroSugerido!}"></label>
    <button type="submit">Buscar</button>
    <#if (nomeCliente!"")?has_content || (livroSugerido!"")?has_content>
        <a href="/sugestoes">Limpar</a>
    </#if>
</form>

<#assign filtrando = (nomeCliente!"")?has_content || (livroSugerido!"")?has_content>

<#if sugestoes?size == 0>
    <#if filtrando>
        <p>Nenhuma sugestão encontrada
            <#if (nomeCliente!"")?has_content>do cliente “${nomeCliente}”</#if><#if (nomeCliente!"")?has_content && (livroSugerido!"")?has_content> e </#if><#if (livroSugerido!"")?has_content>com livro contendo “${livroSugerido}”</#if>.
        </p>
    <#else>
        <p>Nenhuma sugestão recebida ainda.</p>
    </#if>
<#else>
    <p>
        <#if filtrando>
            ${sugestoes?size} ${(sugestoes?size == 1)?then("sugestão encontrada", "sugestões encontradas")}.
        <#else>
            ${sugestoes?size} ${(sugestoes?size == 1)?then("sugestão", "sugestões")} no total.
        </#if>
    </p>
    <ul>
        <#list sugestoes as sugestao>
            <li>${sugestao.livroSugerido} (sugerido por ${sugestao.nomeCliente})</li>
        </#list>
    </ul>
</#if>
