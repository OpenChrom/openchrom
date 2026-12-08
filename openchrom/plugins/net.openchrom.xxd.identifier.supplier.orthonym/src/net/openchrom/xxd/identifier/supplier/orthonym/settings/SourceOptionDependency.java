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

import java.util.Map;

import org.eclipse.chemclipse.support.settings.ISettingsDependency;
import org.eclipse.chemclipse.support.settings.SettingsPropertyState;

import net.openchrom.xxd.identifier.supplier.orthonym.model.SourceOption;

public class SourceOptionDependency implements ISettingsDependency {

	private static final String SOURCE_VALUE = "sourceValue";

	@Override
	public Map<String, SettingsPropertyState> getFieldStates(Object value) {

		SettingsPropertyState settingsPropertyState;
		if(value instanceof SourceOption sourceOption) {
			settingsPropertyState = switch(sourceOption) {
				case NONE -> SettingsPropertyState.create().enabled(false).description("Match all targets of each identified scan/peak").allowEmpty(true);
				case NAME -> SettingsPropertyState.create().enabled(true).description("Use the name to match the targets to be processed.").allowEmpty(false);
				case CONTRIBUTOR -> SettingsPropertyState.create().enabled(true).description("Use the contributor to match the targets to be processed.").allowEmpty(false);
			};
		} else {
			settingsPropertyState = SettingsPropertyState.create();
		}

		return Map.of(SOURCE_VALUE, settingsPropertyState);
	}
}