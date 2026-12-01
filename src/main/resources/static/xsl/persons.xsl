<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:import href="common.xsl"/>
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <!-- ссылка на место захоронения -->
    <xsl:template name="location-link">
        <xsl:choose>
            <xsl:when test="normalize-space(burialLocationId) != ''">
                <a href="/api/burial-locations/{burialLocationId}">
                    Место №<xsl:value-of select="burialLocationId"/>
                </a>
                <xsl:if test="normalize-space(burialLocationDescription) != ''"> — <xsl:value-of select="burialLocationDescription"/></xsl:if>
            </xsl:when>
            <xsl:otherwise><span class="muted">Не указано</span></xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <!-- список людей -->
    <xsl:template match="/persons">
        <html lang="ru">
            <xsl:call-template name="head">
                <xsl:with-param name="title">Люди</xsl:with-param>
            </xsl:call-template>
            <body>
                <h1>MemoryMap — Люди</h1>
                <xsl:call-template name="nav"/>
                <div class="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th><th>Имя</th><th>Фамилия</th>
                                <th>Дата рождения</th><th>Дата смерти</th><th>Место захоронения</th>
                            </tr>
                        </thead>
                        <tbody>
                            <xsl:apply-templates select="person" mode="row"/>
                            <xsl:if test="not(person)">
                                <tr><td colspan="6" class="empty">Записей пока нет.</td></tr>
                            </xsl:if>
                        </tbody>
                    </table>
                </div>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="person" mode="row">
        <tr>
            <td><a href="/api/persons/{id}"><xsl:value-of select="id"/></a></td>
            <td><xsl:value-of select="firstName"/></td>
            <td><xsl:value-of select="lastName"/></td>
            <td><xsl:value-of select="birthDate"/></td>
            <td><xsl:value-of select="deathDate"/></td>
            <td><xsl:call-template name="location-link"/></td>
        </tr>
    </xsl:template>

    <!-- один человек -->
    <xsl:template match="/person">
        <html lang="ru">
            <xsl:call-template name="head">
                <xsl:with-param name="title" select="concat(lastName, ' ', firstName)"/>
            </xsl:call-template>
            <body>
                <h1><xsl:value-of select="lastName"/><xsl:text> </xsl:text><xsl:value-of select="firstName"/></h1>
                <xsl:call-template name="nav"/>
                <div class="card">
                    <dl>
                        <dt>ID</dt><dd><xsl:value-of select="id"/></dd>
                        <dt>Имя</dt><dd><xsl:value-of select="firstName"/></dd>
                        <dt>Фамилия</dt><dd><xsl:value-of select="lastName"/></dd>
                        <dt>Дата рождения</dt><dd><xsl:value-of select="birthDate"/></dd>
                        <dt>Дата смерти</dt><dd><xsl:value-of select="deathDate"/></dd>
                        <dt>Описание</dt><dd><xsl:value-of select="description"/></dd>
                        <dt>Место захоронения</dt><dd><xsl:call-template name="location-link"/></dd>
                    </dl>
                </div>
                <a href="/api/persons">← Ко всем людям</a>
            </body>
        </html>
    </xsl:template>

</xsl:stylesheet>