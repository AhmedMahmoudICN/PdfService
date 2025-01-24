Service context root must be "pdfService"


Creating the fonts file:
   1-  In JasperSoft Studio, click Window > Preferences. In the Preferences window, click JasperSoft Studio > Fonts
   2-  The list of fonts available to JasperSoft appears. If the necessary font is not in the list, click the Add button
   3-   Enter a name for the new font. This name will appear in the Studio client when working with text as one of the selectable fonts
   4-  Use the browse buttons to find the TrueType Font (ttf) files for the normal, bold, italic, and bold-italic fonts
  5-   Select "Identity-H (Unicode with horizontal writing)" for the PDF Encoding. If a non-Unicode character encoding is chosen, characters outside that encoding will not be visible in PDF reports. For example,           with     the CP1252 encoding, only characters in the extended Latin alphabet are supported; letters in the Greek or Cyrillic alphabets will not work
  6-  Click the Finish button to add this font to JasperSoft Studio
  7-  Select the font or fonts to export and click the Export button
  8-  In the new dialog box, select a location for the export file; specify a name for the file; and select the file type *.jar
  9- Copy exported jar file to IBM websphere  deployed application web-inf lib folder 
  
  All font files and jars in lib project folder 

