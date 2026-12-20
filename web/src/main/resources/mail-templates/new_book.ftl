<#ftl output_format="HTML" auto_esc=true>
<#include "layout/header.ftl">
<h2 style="margin:0 0 16px;color:#20384d;">Нова книга додана до каталогу</h2>
<div style="background:#f2f6fa;border:1px solid #d5e0e9;border-radius:8px;padding:20px;">
    <p style="margin:0 0 10px;">Назва: <strong>${title}</strong></p>
    <p style="margin:0 0 10px;">Автор: <strong>${author}</strong></p>
    <p style="margin:0 0 10px;">Рік видання: <strong>${year?c}</strong></p>
    <#if year lt 2000>
        <p style="background:#fff0d4;color:#795000;padding:12px;border:1px solid #e8ca85;border-radius:5px;">
            <strong>Раритетне видання!</strong>
        </p>
    </#if>
    <#if comments?? && comments?has_content>
        <p>Коментарі:</p>
        <ul>
            <#list comments as comment>
                <li>${comment}</li>
            </#list>
        </ul>
    </#if>
    <p style="margin:0;color:#526373;font-size:14px;">Дата додавання: ${added?datetime?string("yyyy-MM-dd HH:mm")}</p>
</div>
<p style="margin:24px 0 8px;">
    <a href="${baseUrl}/comments?bookId=${id?c}"
       style="display:inline-block;background:#28536d;color:#fff;padding:12px 20px;text-decoration:none;border-radius:5px;">
        Переглянути книгу
    </a>
</p>
<#include "layout/footer.ftl">
