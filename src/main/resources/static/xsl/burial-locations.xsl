<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:import href="common.xsl"/>
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <!-- ссылки на людей -->
    <xsl:template name="people-links">
        <xsl:for-each select="personIds">
            <xsl:variable name="i" select="position()"/>
            <xsl:if test="$i &gt; 1">, </xsl:if>
            <a href="/api/persons/{.}"><xsl:value-of select="../personNames[$i]"/></a>
        </xsl:for-each>
        <xsl:if test="not(personIds)"><span class="muted">Нет</span></xsl:if>
    </xsl:template>

    <xsl:template name="exact-text">
        <xsl:choose>
            <xsl:when test="exact = 'true'">Точные</xsl:when>
            <xsl:otherwise>Приблизительные</xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <!-- список мест -->
    <xsl:template match="/burialLocations">
        <html lang="ru">
            <xsl:call-template name="head">
                <xsl:with-param name="title">Места захоронения</xsl:with-param>
            </xsl:call-template>
            <body>
                <h1>MemoryMap — Места захоронения</h1>
                <xsl:call-template name="nav"/>
                <div class="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th><th>Люди</th><th>Широта</th><th>Долгота</th>
                                <th>Точность координат</th><th>Описание</th>
                            </tr>
                        </thead>
                        <tbody>
                            <xsl:apply-templates select="burialLocation" mode="row"/>
                            <xsl:if test="not(burialLocation)">
                                <tr><td colspan="6" class="empty">Места захоронения пока не добавлены.</td></tr>
                            </xsl:if>
                        </tbody>
                    </table>
                </div>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="burialLocation" mode="row">
        <tr>
            <td><a href="/api/burial-locations/{id}"><xsl:value-of select="id"/></a></td>
            <td><xsl:call-template name="people-links"/></td>
            <td><xsl:value-of select="latitude"/></td>
            <td><xsl:value-of select="longitude"/></td>
            <td><xsl:call-template name="exact-text"/></td>
            <td><xsl:value-of select="description"/></td>
        </tr>
    </xsl:template>

    <!-- одно место -->
    <xsl:template match="/burialLocation">
        <html lang="ru">
            <xsl:call-template name="head">
                <xsl:with-param name="title" select="concat('Место №', id)"/>
            </xsl:call-template>
            <body>
                <h1>Место захоронения №<xsl:value-of select="id"/></h1>
                <xsl:call-template name="nav"/>
                <div class="card">
                    <dl>
                        <dt>ID</dt><dd><xsl:value-of select="id"/></dd>
                        <dt>Люди</dt><dd><xsl:call-template name="people-links"/></dd>
                        <dt>Широта</dt><dd><xsl:value-of select="latitude"/></dd>
                        <dt>Долгота</dt><dd><xsl:value-of select="longitude"/></dd>
                        <dt>Точность координат</dt><dd><xsl:call-template name="exact-text"/></dd>
                        <dt>Описание</dt><dd><xsl:value-of select="description"/></dd>
                    </dl>
                </div>
                <a href="/api/burial-locations">← Ко всем местам</a>
            </body>
        </html>
    </xsl:template>

</xsl:stylesheet>