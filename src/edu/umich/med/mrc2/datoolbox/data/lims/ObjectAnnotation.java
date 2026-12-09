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
 ******************************************************************************/

package edu.umich.med.mrc2.datoolbox.data.lims;

import java.io.File;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

import javax.swing.text.BadLocationException;
import javax.swing.text.Document;

import org.openscience.cdk.interfaces.IChemModel;

import edu.umich.med.mrc2.datoolbox.data.AnnotatedObject;
import edu.umich.med.mrc2.datoolbox.data.enums.AnnotatedObjectType;
import edu.umich.med.mrc2.datoolbox.data.enums.DataPrefix;
import edu.umich.med.mrc2.datoolbox.data.enums.DocumentFormat;

public class ObjectAnnotation implements Comparable<ObjectAnnotation>, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 2504173546662713324L;

	private String uniqueId;
	private AnnotatedObjectType annotatedObjectType;
	private String annotatedObjectId;
	private String doi;
	private Date dateCreated;
	private Date lastModified;
	private LIMSUser createBy;
	private LIMSUser lastModifiedBy;
	private transient Document rtfDocument;
	private String linkedDocumentId;
	private String linkedDocumentName;
	private DocumentFormat linkedDocumentFormat;
	private transient IChemModel chemModel;
	private String chemModelNotes;
	private File linkedDocumentFile;	
	
	public ObjectAnnotation() {
		super();
		uniqueId = DataPrefix.ANNOTATION.getName() + UUID.randomUUID().toString();
		this.dateCreated = new Date();
		this.lastModified = new Date();
	}

	/**
	 * Create new empty annotation for AnnotatedObject
	 */
	public ObjectAnnotation(
			AnnotatedObject annotatedObject,
			LIMSUser createBy) {
		this();
	
		//	Replaced by sequence-based ID when inserted in the database
		//	Is necessary to calculate hash value				
		this.annotatedObjectType = annotatedObject.getAnnotatedObjectType();
		this.annotatedObjectId = annotatedObject.getId();
		this.createBy = createBy;
		this.lastModifiedBy = createBy;
	}
	
	/**
	 * Instantiate Annotation with linked document from values stored in the database
	 */
	public ObjectAnnotation(
			String uniqueId, 
			AnnotatedObjectType annotatedObjectType, 
			String annotatedObjectId,
			Date dateCreated, 
			Date lastModified, 
			LIMSUser createBy, 
			LIMSUser lastModifiedBy,
			String linkedDocumentId) {
		this();
		this.uniqueId = uniqueId;
		this.annotatedObjectType = annotatedObjectType;
		this.annotatedObjectId = annotatedObjectId;
		this.dateCreated = dateCreated;
		this.lastModified = lastModified;
		this.createBy = createBy;
		this.lastModifiedBy = lastModifiedBy;
		this.linkedDocumentId = linkedDocumentId;
	}

	/**
	 * Create new document-based annotation
	 * Needs database document ID, so document should be already uploaded to  database
	 */
	public ObjectAnnotation(
			AnnotatedObjectType annotatedObjectType,
			String annotatedObjectId,
			String documentId,
			LIMSUser createBy) {
		this();		
		//	Replaced by sequence-based ID when inserted in the database
		//	Is necessary to calculate hash value		
		this.annotatedObjectType = annotatedObjectType;
		this.annotatedObjectId = annotatedObjectId;
		this.linkedDocumentId = documentId;
		this.createBy = createBy;
		this.lastModifiedBy = createBy;
	}

	@Override
	public int compareTo(ObjectAnnotation o) {
		return uniqueId.compareTo(o.getUniqueId());
	}

    @Override
    public boolean equals(Object obj) {

        if (obj == null)
            return false;
        
		if (obj == this)
			return true;

        if (!ObjectAnnotation.class.isAssignableFrom(obj.getClass()))
            return false;

        final ObjectAnnotation other = (ObjectAnnotation) obj;

        if ((this.uniqueId == null) ? (other.getUniqueId() != null) : !this.uniqueId.equals(other.getUniqueId()))
            return false;

        return true;
    }

    @Override
    public int hashCode() {

        int hash = 3;
        hash = 53 * hash + (this.uniqueId != null ? this.uniqueId.hashCode() : 0);
        return hash;
    }

	public String getUniqueId() {
		return uniqueId;
	}

	public Document getRtfDocument() {
		return rtfDocument;
	}

	public void setRtfDocument(Document rtfDocument) {
		this.rtfDocument = rtfDocument;
	}

	public AnnotatedObjectType getAnnotatedObjectType() {
		return annotatedObjectType;
	}

	public String getAnnotatedObjectId() {
		return annotatedObjectId;
	}

	public String getDoi() {
		return doi;
	}

	public Date getDateCreated() {
		return dateCreated;
	}

	public Date getLastModified() {
		return lastModified;
	}

	public LIMSUser getCreateBy() {
		return createBy;
	}

	public LIMSUser getLastModifiedBy() {
		return lastModifiedBy;
	}

	public String getLinkedDocumentId() {
		return linkedDocumentId;
	}

	public String getLinkedDocumentName() {
		return linkedDocumentName;
	}

	public DocumentFormat getLinkedDocumentFormat() {
		return linkedDocumentFormat;
	}

	public void setDoi(String doi) {
		this.doi = doi;
	}

	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}

	public void setLastModifiedBy(LIMSUser lastModifiedBy) {
		this.lastModifiedBy = lastModifiedBy;
	}

	public void setLinkedDocumentId(String linkedDocumentId) {
		this.linkedDocumentId = linkedDocumentId;
	}

	public void setLinkedDocumentName(String linkedDocumentName) {
		this.linkedDocumentName = linkedDocumentName;
	}

	public void setLinkedDocumentFormat(DocumentFormat linkedDocumentFormat) {
		this.linkedDocumentFormat = linkedDocumentFormat;
	}
	
	/**
	 * Set maxLength to negative number to get complete text
	 * @param maxLength
	 * @return
	 * @throws BadLocationException 
	 */
	public String getText(int maxLength) throws BadLocationException {
		
		String text = "";
		String trailing = "";
		if(rtfDocument != null) {
		
			int length = rtfDocument.getLength();
			if(maxLength > 0 && length > maxLength) {
				length = maxLength;
				trailing = " ...";
			}			
			text = rtfDocument.getText(0, length);
			return text + trailing;
		}
		if(linkedDocumentId != null)
			return linkedDocumentName;
		
		return text;
	}

	public void setUniqueId(String uniqueId) {
		this.uniqueId = uniqueId;
	}

	public IChemModel getChemModel() {
		return chemModel;
	}

	public void setChemModel(IChemModel chemModel) {
		this.chemModel = chemModel;
	}
	public boolean isEmpty() {
		
		if(rtfDocument != null)
			return false;
		
		if(chemModel != null)
			return false;
		
		if(linkedDocumentId != null)
			return false;
		
		return true;
	}

	public String getChemModelNotes() {
		return chemModelNotes;
	}

	public void setChemModelNotes(String chemModelNotes) {
		this.chemModelNotes = chemModelNotes;
	}

	public File getLinkedDocumentFile() {
		return linkedDocumentFile;
	}

	public void setLinkedDocumentFile(File linkedDocumentFile) {
		this.linkedDocumentFile = linkedDocumentFile;
	}

	public void setAnnotatedObjectId(String annotatedObjectId) {
		this.annotatedObjectId = annotatedObjectId;
	}
}



















