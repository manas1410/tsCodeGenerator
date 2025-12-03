package com.example.tsgenerator.handlers;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.window.Window;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.handlers.HandlerUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class SampleHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
        TsGenDialog dialog = new TsGenDialog(window.getShell());

        if (dialog.open() == Window.OK) {
            String outDir = dialog.outputPath;
            String xmlPath1 = dialog.xmlPath1;

            // 1. Validation: Check if inputs are empty
            if (xmlPath1.isEmpty() || dialog.xmlPath2.isEmpty() || outDir.isEmpty()) {
                MessageDialog.openError(window.getShell(), "Error", "Please select all XML inputs and Output folder.");
                return null;
            }

            // 2. Parse XML to get the Base Name
            String baseName = extractNameFromXml(xmlPath1);

            // If parsing failed or Name attribute wasn't found, stop and show error
            if (baseName == null || baseName.trim().isEmpty()) {
                MessageDialog.openError(window.getShell(), "Error", 
                    "Could not find a valid 'Name' attribute in the root of XML 1.");
                return null;
            }

            int count = 0;

            try {
                // 3. Generate Files using the extracted Base Name
                
                // Logic for Main.ts -> e.g., DeactivateRoutingPcrsMain.ts
                if (dialog.doMain) {
                    String fileName = baseName + "Main.ts";
                    createTsFile(outDir, fileName, baseName + "Main");
                    count++;
                }

                // Logic for ViewForm.ts -> e.g., DeactivateRoutingPcrsViewForm.ts
                if (dialog.doViewForm) {
                    String fileName = baseName + "ViewForm.ts";
                    createTsFile(outDir, fileName, baseName + "ViewForm");
                    count++;
                }

                // Logic for Grid.ts -> e.g., DeactivateRoutingPcrsGrid.ts
                if (dialog.doGrid) {
                    String fileName = baseName + "Grid.ts";
                    createTsFile(outDir, fileName, baseName + "Grid");
                    count++;
                }

                // 4. Success Message
                if (count > 0) {
                    MessageDialog.openInformation(window.getShell(), "Success", 
                        count + " files generated for entity: " + baseName);
                } else {
                    MessageDialog.openInformation(window.getShell(), "Info", "No files selected for generation.");
                }

            } catch (IOException e) {
                MessageDialog.openError(window.getShell(), "Error", "File creation failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Helper method to parse the XML and find the 'Name' attribute in the root element.
     */
    private String extractNameFromXml(String filePath) {
        try {
            File fXmlFile = new File(filePath);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            
            // Parse the file
            Document doc = dBuilder.parse(fXmlFile);
            
            // Normalize structure
            doc.getDocumentElement().normalize();
            
            // Get the Root Element (e.g., <QADView>)
            Element root = doc.getDocumentElement();
            
            // Fetch the "Name" attribute
            String extractedName = root.getAttribute("Name");
            
            return extractedName;
            
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Return null if parsing fails
        }
    }

    /**
     * Helper method to write the TS file
     */
    private void createTsFile(String directoryPath, String fileName, String className) throws IOException {
        File folder = new File(directoryPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File resultFile = new File(folder, fileName);

        try (FileWriter writer = new FileWriter(resultFile)) {
            writer.write("// Auto-generated file: " + fileName + "\n");
            writer.write("// Generated based on XML Name attribute\n\n");
            writer.write("export class " + className + " {\n");
            writer.write("    constructor() {\n");
            writer.write("        console.log('Hello World from " + className + "');\n");
            writer.write("    }\n");
            writer.write("}\n");
        }
    }
}