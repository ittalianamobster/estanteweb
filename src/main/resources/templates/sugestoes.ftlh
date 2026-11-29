<!DOCTYPE html>
<html>

<head>
    <title>Sugestões - EstanteWeb</title>
</head>

<body>
    <#include "cabecalho.ftlh">

        <h1>Sugestões de leitura</h1>

        <#if enviada?? && enviada>
            <p style="color: green;">Sugestão enviada com sucesso!</p>
        </#if>

        <form method="get" action="/sugestoes">
            <input type="text" name="nomeCliente" placeholder="Nome do cliente" value="${nomeCliente!""}">
            <input type="text" name="livroSugerido" placeholder="Livro sugerido" value="${livroSugerido!""}">
            <button type="submit">Buscar</button>
            <a href="/sugestoes">Limpar</a>
        </form>

        <#assign temFiltro=(nomeCliente!"")?trim?has_content || (livroSugerido!"")?trim?has_content>

            <#if sugestoes?size==0>
                <#if temFiltro>
                    <p>Nenhuma sugestão encontrada
                        <#if (nomeCliente!"")?trim?has_content> para o cliente "${nomeCliente}"</#if>
                        <#if (livroSugerido!"")?trim?has_content> com o livro "${livroSugerido}"</#if>.
                    </p>
                    <#else>
                        <p>Nenhuma sugestão cadastrada ainda.</p>
                </#if>
                <#else>
                    <p>${sugestoes?size} sugestão(ões) encontrada(s).</p>
                    <ul>
                        <#list sugestoes as sugestao>
                            <li>${sugestao.nomeCliente} sugeriu: ${sugestao.livroSugerido}</li>
                        </#list>
                    </ul>
            </#if>
</body>

</html>