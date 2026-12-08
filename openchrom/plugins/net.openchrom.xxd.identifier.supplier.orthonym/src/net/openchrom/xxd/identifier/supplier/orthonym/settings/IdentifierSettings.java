/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * SPDX-License-Identifier: MIT
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package net.openchrom.xxd.identifier.supplier.orthonym.settings;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.chemclipse.chromatogram.xxd.identifier.settings.IChromatogramIdentifierSettings;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.identifier.AbstractIdentifierSettings;
import org.eclipse.chemclipse.support.literature.LiteratureReference;
import org.eclipse.chemclipse.support.settings.DependencySettingsProperty;
import org.eclipse.chemclipse.support.settings.StringSettingsProperty;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import net.openchrom.xxd.identifier.supplier.orthonym.model.SourceOption;

public class IdentifierSettings extends AbstractIdentifierSettings implements IChromatogramIdentifierSettings {

	private static final Logger logger = Logger.getLogger(IdentifierSettings.class);

	@JsonProperty(value = "Source (Option)", defaultValue = "NONE")
	@DependencySettingsProperty(dependency = SourceOptionDependency.class)
	private SourceOption sourceOption = SourceOption.NONE;
	@JsonProperty(value = "Source (Value)", defaultValue = "")
	@JsonPropertyDescription("Define the value of the selected source.")
	@StringSettingsProperty(allowEmpty = true)
	private String sourceValue = "";
	@JsonProperty(value = "Delete Targets (Rejected)", defaultValue = "false")
	private boolean deleteTargetsRejected = false;

	public SourceOption getSourceOption() {

		return sourceOption;
	}

	public void setSourceOption(SourceOption sourceOption) {

		this.sourceOption = sourceOption;
	}

	public String getSourceValue() {

		return sourceValue;
	}

	public void setSourceValue(String sourceValue) {

		this.sourceValue = sourceValue;
	}

	public boolean isDeleteTargetsRejected() {

		return deleteTargetsRejected;
	}

	public void setDeleteTargetsRejected(boolean deleteTargetsRejected) {

		this.deleteTargetsRejected = deleteTargetsRejected;
	}

	@Override
	public List<LiteratureReference> getLiteratureReferences() {

		List<LiteratureReference> literatureReferences = new ArrayList<>();
		literatureReferences.add(createLiteratureReference("15009769.ris", "10.26434/chemrxiv.15009769/v1"));
		return literatureReferences;
	}

	private static LiteratureReference createLiteratureReference(String file, String doi) {

		String content;
		try {
			content = new String(IdentifierSettings.class.getResourceAsStream(file).readAllBytes());
		} catch(IOException | NullPointerException e) {
			content = doi;
			logger.warn(e);
		}
		return new LiteratureReference(content);
	}
}