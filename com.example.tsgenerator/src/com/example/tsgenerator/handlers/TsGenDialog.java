package com.example.tsgenerator.handlers;

import org.eclipse.jface.dialogs.IMessageProvider;
import org.eclipse.jface.dialogs.TitleAreaDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.DirectoryDialog;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

public class TsGenDialog extends TitleAreaDialog {

    private Text txtXml1;
    private Text txtXml2;
    private Text txtOutput;
    
    // The 3 Checkboxes
    private Button chkMain;
    private Button chkViewForm;
    private Button chkGrid;

    // Public variables to access results
    public String xmlPath1;
    public String xmlPath2;
    public String outputPath;
    
    public boolean doMain;
    public boolean doViewForm;
    public boolean doGrid;

    public TsGenDialog(Shell parentShell) {
        super(parentShell);
    }

    @Override
    public void create() {
        super.create();
        setTitle("TypeScript Generator");
        setMessage("Select inputs and files to generate", IMessageProvider.INFORMATION);
    }

    @Override
    protected Control createDialogArea(Composite parent) {
        Composite area = (Composite) super.createDialogArea(parent);
        Composite container = new Composite(area, SWT.NONE);
        container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        GridLayout layout = new GridLayout(3, false);
        container.setLayout(layout);

        // --- Row 1: XML 1 ---
        createLabel(container, "Input XML 1:");
        txtXml1 = createText(container);
        createBrowseButton(container, txtXml1, false);

        // --- Row 2: XML 2 ---
        createLabel(container, "Input XML 2:");
        txtXml2 = createText(container);
        createBrowseButton(container, txtXml2, false);

        // --- Row 3: Output Folder ---
        createLabel(container, "Output Folder:");
        txtOutput = createText(container);
        createBrowseButton(container, txtOutput, true);

        // --- Row 4: Checkboxes ---
        Label lblOptions = new Label(container, SWT.NONE);
        lblOptions.setText("Generate Files:");
        lblOptions.setLayoutData(new GridData(SWT.BEGINNING, SWT.TOP, false, false));

        // Create a sub-container to stack checkboxes vertically
        Composite checkGroup = new Composite(container, SWT.NONE);
        checkGroup.setLayout(new GridLayout(1, false)); // 1 column layout for vertical stacking
        checkGroup.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, false, 2, 1)); // Span remaining 2 cols

        chkMain = new Button(checkGroup, SWT.CHECK);
        chkMain.setText("Main.ts");
        
        chkViewForm = new Button(checkGroup, SWT.CHECK);
        chkViewForm.setText("ViewForm.ts");
        
        chkGrid = new Button(checkGroup, SWT.CHECK);
        chkGrid.setText("Grid.ts");

        return area;
    }

    // Helpers
    private void createLabel(Composite container, String text) {
        Label l = new Label(container, SWT.NONE);
        l.setText(text);
    }

    private Text createText(Composite container) {
        Text t = new Text(container, SWT.BORDER);
        t.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        return t;
    }

    private void createBrowseButton(Composite container, final Text targetText, final boolean isFolder) {
        Button btn = new Button(container, SWT.PUSH);
        btn.setText("Browse...");
        btn.addSelectionListener(new SelectionAdapter() {
            @Override
            public void widgetSelected(SelectionEvent e) {
                String selected;
                if (isFolder) {
                    DirectoryDialog dlg = new DirectoryDialog(getShell());
                    selected = dlg.open();
                } else {
                    FileDialog dlg = new FileDialog(getShell(), SWT.OPEN);
                    dlg.setFilterExtensions(new String[] { "*.xml" });
                    selected = dlg.open();
                }
                if (selected != null) {
                    targetText.setText(selected);
                }
            }
        });
    }

    @Override
    protected void okPressed() {
        // Save values
        xmlPath1 = txtXml1.getText();
        xmlPath2 = txtXml2.getText();
        outputPath = txtOutput.getText();
        
        // Save Checkbox states
        doMain = chkMain.getSelection();
        doViewForm = chkViewForm.getSelection();
        doGrid = chkGrid.getSelection();
        
        super.okPressed();
    }
}