package com.dnamutation.model;

import javafx.beans.property.*;

public class MutationResult {

    private final IntegerProperty position;
    private final StringProperty  type;
    private final StringProperty  refBase;
    private final StringProperty  mutBase;
    private final StringProperty  refCodon;
    private final StringProperty  mutCodon;
    private final StringProperty  refAa;
    private final StringProperty  mutAa;
    private final StringProperty  classification;
    private final StringProperty  description;

    public MutationResult(int position, String type, String refBase,
                          String mutBase, String refCodon, String mutCodon,
                          String refAa, String mutAa, String classification,
                          String description) {
        this.position       = new SimpleIntegerProperty(position);
        this.type           = new SimpleStringProperty(type);
        this.refBase        = new SimpleStringProperty(refBase);
        this.mutBase        = new SimpleStringProperty(mutBase);
        this.refCodon       = new SimpleStringProperty(refCodon);
        this.mutCodon       = new SimpleStringProperty(mutCodon);
        this.refAa          = new SimpleStringProperty(refAa);
        this.mutAa          = new SimpleStringProperty(mutAa);
        this.classification = new SimpleStringProperty(classification);
        this.description    = new SimpleStringProperty(description);
    }

    public IntegerProperty positionProperty()       { return position; }
    public StringProperty  typeProperty()           { return type; }
    public StringProperty  refBaseProperty()        { return refBase; }
    public StringProperty  mutBaseProperty()        { return mutBase; }
    public StringProperty  refCodonProperty()       { return refCodon; }
    public StringProperty  mutCodonProperty()       { return mutCodon; }
    public StringProperty  refAaProperty()          { return refAa; }
    public StringProperty  mutAaProperty()          { return mutAa; }
    public StringProperty  classificationProperty() { return classification; }
    public StringProperty  descriptionProperty()    { return description; }

    public int    getPosition()       { return position.get(); }
    public String getType()           { return type.get(); }
    public String getRefBase()        { return refBase.get(); }
    public String getMutBase()        { return mutBase.get(); }
    public String getRefCodon()       { return refCodon.get(); }
    public String getMutCodon()       { return mutCodon.get(); }
    public String getRefAa()          { return refAa.get(); }
    public String getMutAa()          { return mutAa.get(); }
    public String getClassification() { return classification.get(); }
    public String getDescription()    { return description.get(); }
}