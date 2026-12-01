<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:template name="head">
        <xsl:param name="title"/>
        <head>
            <meta charset="UTF-8"/>
            <title>MemoryMap — <xsl:value-of select="$title"/></title>
            <style>
                * { box-sizing: border-box; }
                body { font-family: Arial, sans-serif; max-width: 1200px; margin: 40px auto;
                padding: 0 20px; color: #333; background: #f5f7fa; }
                h1 { color: #245b8f; margin-bottom: 12px; }
                a { color: #245b8f; text-decoration: none; }
                a:hover { text-decoration: underline; }
                .navigation { display: flex; gap: 20px; margin-bottom: 25px; }
                .card, .table-container { background: white; border-radius: 8px;
                box-shadow: 0 2px 8px rgba(0,0,0,.08); margin: 20px 0; }
                .card { padding: 24px; }
                .table-container { overflow-x: auto; }
                table { width: 100%; border-collapse: collapse; }
                th, td { padding: 13px 15px; border-bottom: 1px solid #ddd;
                text-align: left; vertical-align: top; }
                th { background: #eaf1f8; color: #24496d; white-space: nowrap; }
                tbody tr:hover { background: #f4f8fc; }
                dl { display: grid; grid-template-columns: 220px 1fr; gap: 12px 24px; margin: 0; }
                dt { font-weight: bold; color: #24496d; }
                dd { margin: 0; }
                .muted { color: #777; }
                .empty { text-align: center; color: #777; padding: 25px; }
            </style>
        </head>
    </xsl:template>

    <xsl:template name="nav">
        <div class="navigation">
            <a href="/api/persons">Люди</a>
            <a href="/api/burial-locations">Места захоронений</a>
        </div>
    </xsl:template>

</xsl:stylesheet>