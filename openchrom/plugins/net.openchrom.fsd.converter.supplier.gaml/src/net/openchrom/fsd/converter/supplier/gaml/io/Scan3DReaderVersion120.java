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
package net.openchrom.fsd.converter.supplier.gaml.io;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.eclipse.chemclipse.fsd.model.core.ISpectrumFSD;
import org.eclipse.chemclipse.fsd.model.core.implementation.SignalFSD;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.support.xml.XmlParserFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import net.openchrom.fsd.converter.supplier.gaml.model.IVendorSpectrumFSD;
import net.openchrom.fsd.converter.supplier.gaml.model.VendorSpectrumFSD;
import net.openchrom.xxd.converter.supplier.gaml.io.Reader;
import net.openchrom.xxd.converter.supplier.gaml.io.Reader120;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.Coordinates;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.Experiment;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.GAML;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.ObjectFactory;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.Parameter;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.Trace;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.Xdata;
import net.openchrom.xxd.converter.supplier.gaml.v120.model.Ydata;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

/**
 * Reads an excitation/emission matrix. The trace coordinates hold the
 * excitation wavelengths, each Ydata the emission spectrum of one of them.
 */
public class Scan3DReaderVersion120 {

	private static final Logger logger = Logger.getLogger(Scan3DReaderVersion120.class);

	public List<ISpectrumFSD> read(File file) throws IOException {

		List<ISpectrumFSD> spectra = new ArrayList<>();
		try {
			DocumentBuilderFactory documentBuilderFactory = XmlParserFactory.createDocumentBuilderFactory();
			DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
			Document document = documentBuilder.parse(file);
			NodeList nodeList = document.getElementsByTagName(Reader.NODE_GAML);
			JAXBContext jaxbContext = JAXBContext.newInstance(ObjectFactory.class);
			Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
			GAML gaml = (GAML)unmarshaller.unmarshal(nodeList.item(0));
			for(Experiment experiment : gaml.getExperiment()) {
				Date date = null;
				XMLGregorianCalendar collectDate = experiment.getCollectdate();
				if(collectDate != null) {
					date = collectDate.toGregorianCalendar().getTime();
				}
				String shortInfo = null;
				for(Parameter parameter : experiment.getParameter()) {
					if(parameter.getName().equals("FileID")) {
						shortInfo = parameter.getValue();
					}
				}
				for(Trace trace : experiment.getTrace()) {
					List<Double> excitations = new ArrayList<>();
					for(Coordinates coordinates : trace.getCoordinates()) {
						for(double value : Reader120.parseValues(coordinates.getValues())) {
							excitations.add(value);
						}
					}
					int index = 0;
					for(Xdata xdata : trace.getXdata()) {
						double[] x = Reader120.parseValues(xdata.getValues());
						for(Ydata ydata : xdata.getYdata()) {
							double[] y = Reader120.parseValues(ydata.getValues());
							IVendorSpectrumFSD spectrum = new VendorSpectrumFSD();
							spectrum.setDataName(experiment.getName());
							spectrum.setDate(date);
							spectrum.setShortInfo(shortInfo);
							if(index < excitations.size()) {
								spectrum.getExcitation().add(new SignalFSD(excitations.get(index).floatValue(), 0));
							}
							int scans = Math.min(x.length, y.length);
							for(int i = 0; i < scans; i++) {
								spectrum.getEmission().add(new SignalFSD((float)x[i], y[i]));
							}
							spectra.add(spectrum);
							index++;
						}
					}
				}
			}
		} catch(IOException e) {
			logger.warn(e);
		} catch(JAXBException e) {
			logger.warn(e);
		} catch(ParserConfigurationException e) {
			logger.warn(e);
		} catch(SAXException e) {
			logger.warn(e);
		}
		return spectra;
	}
}
