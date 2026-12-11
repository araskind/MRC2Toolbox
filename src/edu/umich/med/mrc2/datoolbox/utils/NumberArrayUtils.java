/*******************************************************************************
 *
 * (C) Copyright 2018-2026 MRC2 (http://mrc2.umich.edu).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Contributors:
 * Alexander Raskind (araskind@med.umich.edu)
 * 
 * This code is modified from EBI JMZML library BinaryDataArray class
 * uk.ac.ebi.jmzml.model.mzml.BinaryDataArray
 *
 ******************************************************************************/

package edu.umich.med.mrc2.datoolbox.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.Inflater;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;

import edu.umich.med.mrc2.datoolbox.data.MsPoint;

public class NumberArrayUtils {
	
	private static final Logger logger = LogManager.getLogger(NumberArrayUtils.class);
	
    public static final int BYTES_64_PRECISION = 8;
    public static final int BYTES_32_PRECISION = 4;
    private static final Base64 base64 = new Base64();
    
    public enum Precision {
        /**
         * Corresponds to the PSI-MS ontology term "MS:1000521" / "32-bit float"
         * and binary data will be represented in the Java primitive: float
         */
        FLOAT32BIT,

        /**
         * Corresponds to the PSI-MS ontology term "MS:1000523" / "64-bit float"
         * and binary data will be represented in the Java primitive: double
         */
        FLOAT64BIT,

        /**
         * Corresponds to the PSI-MS ontology term "MS:1000519" / "32-bit integer"
         * and binary data will be represented in the Java primitive: int
         */
        INT32BIT,

        /**
         * Corresponds to the PSI-MS ontology term "MS:1000522" / "64-bit integer"
         * and binary data will be represented in the Java primitive: long
         */
        INT64BIT,

        /**
         * Corresponds to the PSI-MS ontology term "MS:1001479" / "null-terminated ASCII string"
         * and binary data will be represented in the Java type: String
         */
        NTSTRING
    }
    
    public static synchronized String encodeNumberArray(double[] value) {
    	
        ByteBuffer buffer = ByteBuffer.allocate(value.length * BYTES_64_PRECISION);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        for (double aDoubleArray : value)
            buffer.putDouble(aDoubleArray);
        
        byte[] data = buffer.array();
        byte[] compressed = gzipCompress(data);
        byte[] binArray = null;

		binArray = base64.encode(compressed);
        return new String(binArray, StandardCharsets.US_ASCII);
    }
    
    public static synchronized String encodeNumberArrayWithPrecision(double[] value, int decimals) {
    	
    	long multiplier = (long) Math.pow(10, decimals);
		double[]newValues = new double[value.length];
		for(int i=0; i<value.length; i++)
			newValues[i] =  Math.floor(value[i] * multiplier) / multiplier;
		
		return encodeNumberArray(newValues);
    }
    
    public static synchronized double[] decodeNumberArray(String encodedValues) {
    	
    	if(encodedValues == null || encodedValues.isBlank())
    		return new double[0];
    	
    	byte[] compressed = encodedValues.getBytes(StandardCharsets.US_ASCII);
    	byte[]decoded = base64.decode(compressed); 	
    	byte[] uncompressed = gzipUncompress(decoded);   	
    	Number[]dataArray = convertData(uncompressed, Precision.FLOAT64BIT);
        return Arrays.asList(dataArray).stream().
        		mapToDouble(Number::doubleValue).toArray();
    }
    
    private static Number[] convertData(byte[] data, Precision prec) {
        int step;
        switch (prec) {
            case FLOAT64BIT, INT64BIT:
                step = 8;
                break;
            case FLOAT32BIT, INT32BIT:
                step = 4;
                break;
            default:
                step = -1;
        }
        // create a Number array of sufficient size
        Number[] resultArray = new Number[data.length / step];
        // create a buffer around the data array for easier retrieval
        ByteBuffer bb = ByteBuffer.wrap(data);
        bb.order(ByteOrder.LITTLE_ENDIAN); // the order is always LITTLE_ENDIAN
        // progress in steps of 4/8 bytes according to the set step
        for (int indexOut = 0; indexOut < data.length; indexOut += step) {
            // Note that the 'getFloat(index)' and getInt(index) methods read the next 4 bytes
            // and the 'getDouble(index)' and getLong(index) methods read the next 8 bytes.
            Number num;
            switch (prec) {
                case FLOAT64BIT:
                    num = bb.getDouble(indexOut);
                    break;
                case INT64BIT:
                    num = bb.getLong(indexOut);
                    break;
                case FLOAT32BIT:
                    num = bb.getFloat(indexOut);
                    break;
                case INT32BIT:
                    num = bb.getInt(indexOut);
                    break;
                default:
                    num = null;
            }
            resultArray[indexOut / step] = num;
        }
        return resultArray;
    }
    
	private static synchronized byte[] gzipCompress(byte[] uncompressedData) {
//        byte[] result = {};
//        try (ByteArrayOutputStream bos = new ByteArrayOutputStream(uncompressedData.length);
//             GZIPOutputStream gzipOS = new GZIPOutputStream(bos)) {
//            gzipOS.write(uncompressedData);
//            result = bos.toByteArray();
//        } catch (IOException e) {
//        	logger.error("Failed to compress the data using gZip", e);
//        }
//        return result;
        if (uncompressedData == null) {
            throw new IllegalArgumentException("uncompressedData must not be null");
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOS = new GZIPOutputStream(bos)) {
            gzipOS.write(uncompressedData);
            // finish() and close() run automatically at the end of try-with-resources
        } catch (IOException e) {
        	logger.error("Failed to compress the data using gZip", e);
		}
        return bos.toByteArray();
    }

	private static synchronized byte[] gzipUncompress(byte[] compressedData) {
//        byte[] result = {};
//        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressedData);
//             ByteArrayOutputStream bos = new ByteArrayOutputStream();
//             GZIPInputStream gzipIS = new GZIPInputStream(bis)) {
//            byte[] buffer = new byte[1024];
//            int len;
//            while ((len = gzipIS.read(buffer)) != -1) {
//                bos.write(buffer, 0, len);
//            }
//            result = bos.toByteArray();
//        } catch (IOException e) {
//        	logger.error("Failed to uncompress the data using gZip", e);
//        }
//        return result;
        if (compressedData == null) {
            throw new IllegalArgumentException("compressedData must not be null");
        }
        int b0 = compressedData[0] & 0xFF;
        int b1 = compressedData[1] & 0xFF;
        if (b0 != 0x1F || b1 != 0x8B) {
            throw new IllegalArgumentException(
                String.format("Not GZIP format (length=%d, firstBytes=0x%02X 0x%02X)",
                    compressedData.length, b0, b1)
            );
        }
        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressedData);
             GZIPInputStream gzipIS = new GZIPInputStream(bis);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            gzipIS.transferTo(bos);
            return bos.toByteArray();
        } catch (IOException e) {
        	logger.error("Failed to uncompress the data using gZip", e);
		}
        return new byte[0];
    }
	
    public static synchronized byte[] compress(byte[] uncompressedData) {
    	
        byte[] temp = new byte[uncompressedData.length / 2];
        int compressedBytes = temp.length;
        while (compressedBytes == temp.length) {
            temp = new byte[temp.length * 2];
            try(Deflater compresser = new Deflater()) {
	            compresser.setInput(uncompressedData);
	            compresser.finish();
	            compressedBytes = compresser.deflate(temp);
            }
        }           
        byte[] data = new byte[compressedBytes];
        System.arraycopy(temp, 0, data, 0, compressedBytes);
        return data;
    }
    
    public static synchronized byte[] decompress(byte[] compressedData) {

		byte[] decompressedData = null;
		try(Inflater decompressor = new Inflater()){
			
			decompressor.setInput(compressedData);
			try (ByteArrayOutputStream bos = new ByteArrayOutputStream(compressedData.length)) {
				runDecompressor(decompressor, bos, new byte[1024]);
				decompressedData = bos.toByteArray();
			} catch (IOException e) {
				logger.error("Failed to uncompress the data using ZLIB", e);
			}
		}
		if (decompressedData == null) {
			throw new IllegalStateException("Decompression of binary data produced no result (null)!");
		}
		return decompressedData;
    }
    
    private static synchronized void runDecompressor(
    		Inflater decompressor, 
    		ByteArrayOutputStream bos,
    		byte[] buf) {
    	while (!decompressor.finished()) {
			try {
				int count = decompressor.inflate(buf);
				if (count == 0 && decompressor.needsInput()) {
					break;
				}
				bos.write(buf, 0, count);
			} catch (DataFormatException e) {
				throw new IllegalStateException(
						"Encountered wrong data format while trying to decompress binary data!", e);
			}
    	}
    }
    
	public static synchronized String encodeStatValues(DescriptiveStatistics stats) {

		if(stats != null && stats.getN() > 0)
			return encodeNumberArray(stats.getValues());
		else
			return null;
	}
	
	public static synchronized double[] decodeValueString(String encodedValues) {
		
		if(encodedValues != null && !encodedValues.isBlank())
			return NumberArrayUtils.decodeNumberArray(encodedValues);
		else
			return new double[0];
	}
	
	/**
	 * Encode collection of MsPoints 
	 * First element encodes MZ values, second - intensity values
	 * @param msPoints
	 * @return
	 */
	public static synchronized String[]encodeMsPoints(Collection<MsPoint>msPoints){
		
		String[]encoded = new String[2];
		double[]mzValues = msPoints.stream().mapToDouble(MsPoint::getMz).toArray();
		encoded[0] = encodeNumberArray(mzValues);
		
		double[]intensityValues = msPoints.stream().
				mapToDouble(p -> Math.floor(p.getIntensity() * 100) / 100).toArray();
		encoded[1] =  encodeNumberArray(intensityValues);
		
		return encoded;
	}
}














