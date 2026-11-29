<!DOCTYPE html>
<html>

<head>
    <title>Acervo EstanteWeb</title>
</head>

<body>
    <#include "cabecalho.ftlh">
        <h1>Acervo EstanteWeb</h1>
        <#if usuarioLogado??>
            <p><a href="/livros/novo">Cadastrar novo livro</a></p>
        </#if>

        <form method="get" action="/livros/html">
            <input type="text" name="q" placeholder="Buscar por título" value="${q!""}">
            <input type="text" name="autor" placeholder="Buscar por autor" value="${autor!""}">
            <button type="submit">Buscar</button>
            <a href="/livros/html">Limpar</a>
        </form>

        <#assign temFiltro=(q!"")?trim?has_content || (autor!"")?trim?has_content>

            <#if livros?size==0>
                <#if temFiltro>
                    <p>Nenhum livro encontrado
                        <#if (q!"")?trim?has_content> com título contendo "${q}"</#if>
                        <#if (autor!"")?trim?has_content> do autor "${autor}"</#if>.
                    </p>
                    <#else>
                        <p>Nenhum livro no acervo no momento</p>
                </#if>
                <#else>
                    <p>${livros?size} livro(s) encontrado(s).</p>
                    <ul>
                        <#list livros as livro>
                            <li>
                                <a href="/livros/${livro.id?c}">${livro.titulo}</a>, de ${livro.autor} (R$
                                ${livro.preco?c})
                            </li>
                        </#list>
                    </ul>
            </#if>
</body>

</html>