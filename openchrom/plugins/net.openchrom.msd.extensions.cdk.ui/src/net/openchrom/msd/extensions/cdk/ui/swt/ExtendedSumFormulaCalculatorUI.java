/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package net.openchrom.msd.extensions.cdk.ui.swt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.rcp.ui.icons.core.ApplicationImageFactory;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImage;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImageProvider;
import org.eclipse.chemclipse.ux.extension.ui.swt.IExtendedPartUI;
import org.eclipse.chemclipse.ux.extension.ui.swt.ISettingsHandler;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.CheckboxTableViewer;
import org.eclipse.jface.viewers.ColumnLabelProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.TableViewerColumn;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.BusyIndicator;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.events.KeyAdapter;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.Text;

import net.openchrom.msd.extensions.cdk.calculator.SumFormulaCalculator;
import net.openchrom.msd.extensions.cdk.calculator.SumFormulaCalculator.MassType;
import net.openchrom.msd.extensions.cdk.calculator.SumFormulaCalculator.SumFormula;
import net.openchrom.msd.extensions.cdk.ui.preferences.PreferencePage;

public class ExtendedSumFormulaCalculatorUI extends Composite implements IExtendedPartUI {

	private static final Logger logger = Logger.getLogger(ExtendedSumFormulaCalculatorUI.class);

	private static final String DEFAULT_MASS = "58.0419"; // C3H6O, acetone (monoisotopic)
	private static final String DEFAULT_DELTA = "0.0005";
	private static final List<String> ELEMENTS = List.of("C", "H", "N", "O", "S", "P", "F", "Cl", "Br", "I", "Si", "Na", "K");
	private static final Set<String> DEFAULT_ELEMENTS = Set.of("C", "H", "N", "O");

	private AtomicReference<Text> textMassControl = new AtomicReference<>();
	private AtomicReference<Text> textDeltaControl = new AtomicReference<>();
	private AtomicReference<ComboViewer> comboMassTypeControl = new AtomicReference<>();
	private AtomicReference<CheckboxTableViewer> elementsControl = new AtomicReference<>();
	private AtomicReference<TableViewer> resultsControl = new AtomicReference<>();
	private AtomicReference<Label> labelStatusControl = new AtomicReference<>();

	private SumFormulaCalculator calculator = new SumFormulaCalculator();

	public ExtendedSumFormulaCalculatorUI(Composite parent, int style) {

		super(parent, style);
		createControl();
	}

	private void createControl() {

		GridLayout gridLayout = new GridLayout(1, true);
		gridLayout.marginWidth = 0;
		gridLayout.marginLeft = 0;
		gridLayout.marginRight = 0;
		setLayout(gridLayout);

		createToolbarMain(this);
		createTables(this);
		createLabelStatus(this);

		initialize();
	}

	private void initialize() {

		updateResults();
	}

	private void createToolbarMain(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		composite.setLayout(new GridLayout(7, false));

		createLabel(composite, "Mass:");
		textMassControl.set(createTextInput(composite, DEFAULT_MASS, "Neutral mass of the analyte [Da]. Press enter to calculate."));
		createLabel(composite, "Delta:");
		textDeltaControl.set(createTextInput(composite, DEFAULT_DELTA, "Allowed mass deviation [Da]. Press enter to calculate."));
		createComboMassType(composite);
		createButtonCalculate(composite);
		createButtonSettings(composite);
	}

	private void createLabel(Composite parent, String text) {

		Label label = new Label(parent, SWT.NONE);
		label.setText(text);
	}

	private Text createTextInput(Composite parent, String value, String tooltip) {

		Text text = new Text(parent, SWT.BORDER);
		text.setText(value);
		text.setToolTipText(tooltip);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.widthHint = 100;
		text.setLayoutData(gridData);
		text.addKeyListener(new KeyAdapter() {

			@Override
			public void keyReleased(KeyEvent e) {

				if(e.keyCode == SWT.LF || e.keyCode == SWT.CR || e.keyCode == SWT.KEYPAD_CR) {
					updateResults();
				}
			}
		});
		return text;
	}

	private void createComboMassType(Composite parent) {

		ComboViewer comboViewer = new ComboViewer(parent, SWT.READ_ONLY);
		comboViewer.setContentProvider(ArrayContentProvider.getInstance());
		comboViewer.setLabelProvider(new LabelProvider() {

			@Override
			public String getText(Object element) {

				return element instanceof MassType massType ? massType.getLabel() : super.getText(element);
			}
		});
		comboViewer.getCombo().setToolTipText("Monoisotopic: most abundant isotopes, as measured by MS. Average: molecular weight.");
		comboViewer.setInput(MassType.values());
		comboViewer.setSelection(new StructuredSelection(MassType.MONOISOTOPIC));
		comboViewer.addSelectionChangedListener(_ -> updateResults());
		comboMassTypeControl.set(comboViewer);
	}

	private void createButtonCalculate(Composite parent) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText("Suggest sum formulas.");
		button.setImage(ApplicationImageFactory.getInstance().getImage(IApplicationImage.IMAGE_EXECUTE, IApplicationImageProvider.SIZE_16x16));
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				updateResults();
			}
		});
	}

	private void createButtonSettings(Composite parent) {

		createSettingsButton(parent, Arrays.asList(PreferencePage.class), new ISettingsHandler() {

			@Override
			public void apply(Display display) {

				updateResults();
			}
		});
	}

	private void createTables(Composite parent) {

		SashForm sashForm = new SashForm(parent, SWT.HORIZONTAL);
		sashForm.setLayoutData(new GridData(GridData.FILL_BOTH));
		createElementsTable(sashForm);
		createResultsTable(sashForm);
		sashForm.setWeights(1, 3);
	}

	private void createElementsTable(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new FillLayout());

		CheckboxTableViewer tableViewer = CheckboxTableViewer.newCheckList(composite, SWT.BORDER | SWT.FULL_SELECTION);
		Table table = tableViewer.getTable();
		table.setHeaderVisible(true);
		table.setLinesVisible(true);
		table.setToolTipText("Select the elements the sum formula may contain.");
		tableViewer.setContentProvider(ArrayContentProvider.getInstance());

		TableViewerColumn column = new TableViewerColumn(tableViewer, SWT.NONE);
		column.getColumn().setText("Atom");
		column.getColumn().setWidth(100);
		column.setLabelProvider(new ColumnLabelProvider() {

			@Override
			public String getText(Object element) {

				return element.toString();
			}
		});

		tableViewer.setInput(ELEMENTS);
		tableViewer.setCheckedElements(DEFAULT_ELEMENTS.toArray());
		tableViewer.addCheckStateListener(_ -> updateResults());
		elementsControl.set(tableViewer);
	}

	private void createResultsTable(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new FillLayout());

		TableViewer tableViewer = new TableViewer(composite, SWT.BORDER | SWT.MULTI | SWT.FULL_SELECTION | SWT.V_SCROLL | SWT.H_SCROLL);
		Table table = tableViewer.getTable();
		table.setHeaderVisible(true);
		table.setLinesVisible(true);
		tableViewer.setContentProvider(ArrayContentProvider.getInstance());

		createColumn(tableViewer, "Formula", 150, sumFormula -> sumFormula.formula());
		createColumn(tableViewer, "Mass [Da]", 120, sumFormula -> String.format(Locale.ROOT, "%.5f", sumFormula.mass()));
		createColumn(tableViewer, "Error [mDa]", 100, sumFormula -> String.format(Locale.ROOT, "%+.3f", sumFormula.error() * 1000));
		createColumn(tableViewer, "Error [ppm]", 100, sumFormula -> String.format(Locale.ROOT, "%+.2f", sumFormula.error() / (sumFormula.mass() - sumFormula.error()) * 1e6));

		resultsControl.set(tableViewer);
	}

	private void createColumn(TableViewer tableViewer, String title, int width, Function<SumFormula, String> text) {

		TableViewerColumn column = new TableViewerColumn(tableViewer, SWT.NONE);
		column.getColumn().setText(title);
		column.getColumn().setWidth(width);
		column.setLabelProvider(new ColumnLabelProvider() {

			@Override
			public String getText(Object element) {

				return element instanceof SumFormula sumFormula ? text.apply(sumFormula) : "";
			}
		});
	}

	private void createLabelStatus(Composite parent) {

		Label label = new Label(parent, SWT.NONE);
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		labelStatusControl.set(label);
	}

	private void updateResults() {

		TableViewer tableViewer = resultsControl.get();
		List<String> elements = new ArrayList<>();
		for(Object element : elementsControl.get().getCheckedElements()) {
			elements.add(element.toString());
		}

		double mass;
		double delta;
		try {
			mass = parseDouble(textMassControl.get().getText());
			delta = parseDouble(textDeltaControl.get().getText());
		} catch(NumberFormatException e) {
			tableViewer.setInput(null);
			setStatus("Please enter a valid mass and delta.");
			return;
		}

		if(mass <= 0 || delta < 0) {
			tableViewer.setInput(null);
			setStatus("The mass must be positive and the delta must not be negative.");
			return;
		}

		if(elements.isEmpty()) {
			tableViewer.setInput(null);
			setStatus("Please select at least one element.");
			return;
		}

		MassType massType = getMassType();
		int maxResults = SumFormulaCalculator.DEFAULT_MAX_RESULTS;
		AtomicReference<List<SumFormula>> results = new AtomicReference<>();
		AtomicReference<Exception> failure = new AtomicReference<>();
		BusyIndicator.showWhile(getDisplay(), () -> {
			try {
				results.set(calculator.calculate(mass, delta, elements, massType, maxResults));
			} catch(Exception e) {
				failure.set(e);
			}
		});

		if(failure.get() != null) {
			logger.warn(failure.get());
			tableViewer.setInput(null);
			setStatus("The calculation failed: " + failure.get().getMessage());
			return;
		}

		List<SumFormula> sumFormulas = results.get();
		tableViewer.setInput(sumFormulas);
		if(sumFormulas.size() >= maxResults) {
			setStatus("Showing the first " + maxResults + " formulas only. Reduce the delta or the selected elements.");
		} else {
			setStatus(sumFormulas.size() + (sumFormulas.size() == 1 ? " formula" : " formulas") + " found.");
		}
	}

	private MassType getMassType() {

		Object selection = comboMassTypeControl.get().getStructuredSelection().getFirstElement();
		return selection instanceof MassType massType ? massType : MassType.MONOISOTOPIC;
	}

	private void setStatus(String message) {

		labelStatusControl.get().setText(message);
	}

	private static double parseDouble(String text) {

		return Double.parseDouble(text.trim().replace(',', '.'));
	}
}
