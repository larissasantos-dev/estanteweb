<#include "cabecalho.ftlh">

<h1>Acervo Estante Web: </h1>

<#if usuarioLogado??>
    <p><a href="/livros/novo">Cadastrar livro novo</a></p>
</#if>

<#-- Missões 1.3, 2.2 e 3.1: GET porque busca é consulta (não altera nada e o endereço pode ser compartilhado) -->
<form method="get" action="/livros/html">
    <label>Título: <input type="text" name="q" value="${q!}"></label>
    <label>Autor: <input type="text" name="autor" value="${autor!}"></label>
    <button type="submit">Buscar</button>
    <#if (q!"")?has_content || (autor!"")?has_content>
        <a href="/livros/html">Limpar</a>
    </#if>
</form>

<#assign filtrando = (q!"")?has_content || (autor!"")?has_content>

<#if livros?size == 0>
    <#if filtrando>
        <p>Nenhum livro encontrado
            <#if (q!"")?has_content>com título contendo “${q}”</#if><#if (q!"")?has_content && (autor!"")?has_content> e </#if><#if (autor!"")?has_content>com autor contendo “${autor}”</#if>.
        </p>
    <#else>
        <p>Nenhum livro foi encontrado no acervo.</p>
    </#if>
<#else>
<p>
    <#if filtrando>
        ${livros?size} ${(livros?size == 1)?then("livro encontrado", "livros encontrados")}.
    <#else>
        ${livros?size} ${(livros?size == 1)?then("livro", "livros")} no acervo.
    </#if>
</p>
<ul>
    <#list livros as livro>
        <li><a href="/livros/${livro.id?c}">${livro.titulo}</a>, de ${livro.autor} (R$ ${livro.preco?c} ) |</li>
    </#list>
</ul>
</#if>
