/*******************************************************************************
 * Copyright (c) 2025, 2026 Lablicate GmbH.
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
package net.openchrom.fsd.converter.supplier.gaml.converter;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

import org.eclipse.chemclipse.converter.core.AbstractFileContentMatcher;
import org.eclipse.chemclipse.support.xml.XmlParserFactory;

import net.openchrom.xxd.converter.supplier.gaml.io.Reader;

public abstract class AbstractFileContentMatcherFluorescence extends AbstractFileContentMatcher {

	protected static final int NO_FLUORESCENCE = -1;

	/**
	 * Returns the number of excitation wavelengths in the coordinates of the
	 * first fluorescence trace, 0 if there are none or {@link #NO_FLUORESCENCE}
	 * if the file is not a GAML fluorescence file.
	 */
	protected int getExcitationCount(File file) {

		XMLInputFactory xmlInputFactory = XmlParserFactory.createInputFactory();

		try (InputStream fileInputStream = new FileInputStream(file)) {
			XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(fileInputStream);

			boolean foundGaml = false;
			boolean isFluorescence = false;
			boolean inCoordinates = false;
			int excitations = 0;

			int events = 0;

			while(reader.hasNext() && events < 1000) {
				int event = reader.next();
				if(event == XMLStreamConstants.START_ELEMENT) {
					String localName = reader.getLocalName();
					if(Reader.NODE_GAML.equals(localName)) {
						foundGaml = true;
					} else if("trace".equals(localName)) {
						String technique = reader.getAttributeValue(null, "technique");
						if(technique != null && "FLUOR".equalsIgnoreCase(technique.trim())) {
							isFluorescence = true;
						}
					} else if("coordinates".equals(localName)) {
						inCoordinates = isFluorescence;
					} else if("values".equals(localName) && inCoordinates) {
						excitations = parseCount(reader.getAttributeValue(null, "numvalues"));
						break;
					} else if("Xdata".equals(localName) && isFluorescence) {
						break;
					}
				} else if(event == XMLStreamConstants.END_ELEMENT && "coordinates".equals(reader.getLocalName())) {
					inCoordinates = false;
				}
				events++;
			}
			if(foundGaml && isFluorescence) {
				return excitations;
			}
		} catch(Exception _) {
			// fail silently
		}
		return NO_FLUORESCENCE;
	}

	private static int parseCount(String numValues) {

		if(numValues == null) {
			return 1;
		}
		try {
			return Integer.parseInt(numValues.trim());
		} catch(NumberFormatException _) {
			return 1;
		}
	}
}
