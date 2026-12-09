package com.inventario.api.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class BooleanToBlobConverter implements AttributeConverter<Boolean, byte[]> {

    @Override
    public byte[] convertToDatabaseColumn(Boolean attribute) {
        if (attribute == null) {
            return new byte[]{0};
        }
        return attribute ? new byte[]{1} : new byte[]{0};
    }

    @Override
    public Boolean convertToEntityAttribute(byte[] dbData) {
        if (dbData == null || dbData.length == 0) {
            return false;
        }
        byte b = dbData[0];
        return b == 1 || b == '1' || b == 't' || b == 'T' || b == 'y' || b == 'Y';
    }
}
