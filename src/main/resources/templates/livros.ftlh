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
            <button type="submit">Buscar</button>
            <a href="/livros/html">Limpar</a>
        </form>

        <#if livros?size==0>
            <#if (q!"")?trim?has_content>
                <p>Nenhum livro encontrado com título contendo "${q}".</p>
                <#else>
                    <p>Nenhum livro no acervo no momento</p>
            </#if>
            <#else>
                <p>${livros?size} livro(s) encontrado(s).</p>
                <ul>
                    <#list livros as livro>
                        <li>
                            <a href="/livros/${livro.id?c}">${livro.titulo}</a>, de ${livro.autor} (R$ ${livro.preco?c})
                        </li>
                    </#list>
                </ul>
        </#if>
</body>

</html>