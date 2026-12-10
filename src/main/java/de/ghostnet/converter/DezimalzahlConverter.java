package de.ghostnet.converter;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.convert.FacesConverter;

import java.math.BigDecimal;

@FacesConverter("ghostnet.Dezimalzahl")
public class DezimalzahlConverter implements Converter<Double> {

    @Override
    public Double getAsObject(FacesContext context, UIComponent component, String wert) {
        if (wert == null || wert.isBlank()) {
            return null;
        }
        String normalisiert = wert.trim().replace(" ", "").replace(',', '.');
        try {
            double zahl = Double.parseDouble(normalisiert);
            if (Double.isNaN(zahl) || Double.isInfinite(zahl)) {
                throw new NumberFormatException();
            }
            return zahl;
        } catch (NumberFormatException e) {
            throw new ConverterException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Bitte eine Zahl eingeben, z. B. 54.321 oder 54,321", null));
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Double wert) {
        if (wert == null) {
            return "";
        }
        return BigDecimal.valueOf(wert).stripTrailingZeros().toPlainString();
    }
}
