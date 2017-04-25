<?xml version="1.0" encoding="ISO-8859-1"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:template match="/rss">
<html>
<body>
<div style="border:1px pink dashed;padding:10px;font-size:large;font-weight:bold">
Pour utiliser ce fil RSS, vous devez indiquer l'adresse de cette page dans votre<br/>
lecteur de fil RSS.
<br/><br/>
To use this RSS file you must specify the current page URL in your RSS reader.
</div>
<br/>
<xsl:value-of select="channel/description" /> :
<ul>
	<xsl:for-each select="channel/item">
	<li>
	  <xsl:element name="a">
		  <xsl:attribute name="href">
			  <xsl:value-of select="link"/>
			</xsl:attribute>

			<xsl:value-of select="title"/>
		</xsl:element>
	</li>
	</xsl:for-each>
</ul>
<xsl:value-of select="channel/copyright" />
</body>
</html>
</xsl:template>
</xsl:stylesheet>