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
package net.openchrom.vsd.converter.supplier.gaml.model;

import org.eclipse.chemclipse.vsd.model.core.ISignalInfrared;
import org.eclipse.chemclipse.vsd.model.implementation.AbstractSignalVSD;
import org.eclipse.chemclipse.vsd.model.implementation.SignalInfrared;

/**
 * An infrared signal that keeps both the absorbance and the transmittance
 * as the vendor supplied them, instead of deriving one from the other.
 * Use it for files that contain both quantities, which need not agree
 * with A = 2 - log10(T) exactly, e.g. because of rounding or baseline correction.
 * <p>
 * {@link Double#NaN} marks a quantity that was not supplied; it is then derived
 * from the other one like in {@link SignalInfrared}. Any other value is valid,
 * including zero and negative values.
 * <p>
 * If the transmittance was supplied, it is the measured quantity returned by {@link #getY()}.
 * Setting one quantity makes it the measured one and drops the stored value of the other,
 * which would no longer match, so the other one is derived from then on.
 */
public class VendorSignalInfrared extends AbstractSignalVSD implements ISignalInfrared {

	private static final long serialVersionUID = 4518839027716361752L;

	private double absorbance;
	private double transmittance;

	/**
	 * Creates a signal with both quantities as the vendor supplied them.
	 * Pass {@link Double#NaN} for a quantity that is not available.
	 *
	 * @param wavenumber
	 *            in 1/cm
	 * @param absorbance
	 *            decadic absorbance
	 * @param transmittance
	 *            in percent
	 */
	public VendorSignalInfrared(double wavenumber, double absorbance, double transmittance) {

		super(wavenumber);
		this.absorbance = absorbance;
		this.transmittance = transmittance;
	}

	@Override
	public double getIntensity() {

		return getAbsorbance();
	}

	@Override
	public void setIntensity(double intensity) {

		setAbsorbance(intensity);
	}

	@Override
	public boolean isTransmittance() {

		return !Double.isNaN(transmittance);
	}

	@Override
	public double getTransmittance() {

		if(!Double.isNaN(transmittance)) {
			return transmittance;
		}
		return 100 * Math.pow(10, -absorbance);
	}

	@Override
	public void setTransmittance(double transmittance) {

		this.transmittance = transmittance;
		this.absorbance = Double.NaN;
	}

	@Override
	public double getAbsorbance() {

		if(!Double.isNaN(absorbance)) {
			return absorbance;
		}
		if(transmittance > 0) {
			return 2 - Math.log10(transmittance);
		}
		return Double.NaN;
	}

	@Override
	public void setAbsorbance(double absorbance) {

		this.absorbance = absorbance;
		this.transmittance = Double.NaN;
	}

	@Override
	public double getY() {

		return isTransmittance() ? transmittance : absorbance;
	}

	@Override
	public String toString() {

		return "VendorSignalInfrared [wavenumber=" + getWavenumber() + ", absorbance=" + absorbance + ", transmittance=" + transmittance + "]";
	}
}
