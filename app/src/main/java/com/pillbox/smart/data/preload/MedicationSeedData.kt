package com.pillbox.smart.data.preload

import com.pillbox.smart.data.db.entity.DrugInteractionEntity
import com.pillbox.smart.data.db.entity.InteractionSeverity
import com.pillbox.smart.data.db.entity.MedicationEntity

object MedicationSeedData {

    fun getMedications(): List<MedicationEntity> = listOf(
        MedicationEntity(
            name = "Doliprane",
            genericName = "Paracétamol",
            dosage = "1000mg",
            category = "Analgesic / Antipyretic",
            description = "Relieves pain and reduces fever. Widely used for headaches, toothache, and flu symptoms.",
            sideEffects = "Rare at normal doses. High doses may cause liver damage.",
            foodNote = "Can be taken with or without food.",
            colorHex = "#7C4DFF",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Ibuprofen",
            genericName = "Ibuprofène",
            dosage = "400mg",
            category = "Anti-inflammatory (NSAID)",
            description = "Reduces inflammation, pain, and fever. Used for arthritis, muscle pain, and menstrual cramps.",
            sideEffects = "May cause stomach upset, nausea, or dizziness. Risk of gastric ulcer with prolonged use.",
            foodNote = "Always take with food or milk to protect the stomach.",
            colorHex = "#00BCD4",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Amoxicilline",
            genericName = "Amoxicilline",
            dosage = "500mg",
            category = "Antibiotic",
            description = "A penicillin-type antibiotic used to treat bacterial infections of the ear, nose, throat, and lungs.",
            sideEffects = "May cause diarrhea, rash, or allergic reaction. Do not use if allergic to penicillin.",
            foodNote = "Can be taken with or without food. Complete the full course.",
            colorHex = "#4CAF50",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Augmentin",
            genericName = "Amoxicilline + Acide Clavulanique",
            dosage = "1g",
            category = "Antibiotic (broad spectrum)",
            description = "Broad-spectrum antibiotic effective against a wider range of bacteria. Used for sinusitis, pneumonia, and UTIs.",
            sideEffects = "Diarrhea, nausea, and rash are common. Avoid if allergic to penicillin.",
            foodNote = "Take at the start of a meal to reduce stomach upset.",
            colorHex = "#FF9800",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Inexium",
            genericName = "Esoméprazole",
            dosage = "20mg",
            category = "Proton Pump Inhibitor",
            description = "Reduces stomach acid production. Used for gastroesophageal reflux, ulcers, and heartburn.",
            sideEffects = "Headache, diarrhea, nausea. Long-term use may affect magnesium levels.",
            foodNote = "Take 30–60 minutes before a meal, preferably in the morning.",
            colorHex = "#E91E63",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Glucophage",
            genericName = "Metformine",
            dosage = "500mg",
            category = "Antidiabetic (Biguanide)",
            description = "Controls blood sugar levels in type 2 diabetes. Also used in PCOS management.",
            sideEffects = "Nausea, diarrhea, stomach upset — usually improve after a few weeks.",
            foodNote = "Always take with meals to reduce gastrointestinal side effects.",
            colorHex = "#9C27B0",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Amlor",
            genericName = "Amlodipine",
            dosage = "5mg",
            category = "Antihypertensive (Calcium Channel Blocker)",
            description = "Lowers blood pressure and reduces chest pain (angina). Relaxes blood vessels.",
            sideEffects = "Ankle swelling, flushing, dizziness, or headache.",
            foodNote = "Can be taken with or without food. Avoid grapefruit juice.",
            colorHex = "#FF6B6B",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Tahor",
            genericName = "Atorvastatine",
            dosage = "20mg",
            category = "Cholesterol (Statin)",
            description = "Lowers LDL cholesterol and triglycerides. Reduces risk of heart attack and stroke.",
            sideEffects = "Muscle pain or weakness, headache, digestive issues.",
            foodNote = "Can be taken any time of day, with or without food.",
            colorHex = "#FFC107",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Spasfon",
            genericName = "Phloroglucinol",
            dosage = "80mg",
            category = "Antispasmodic",
            description = "Relieves smooth muscle spasms. Used for abdominal cramps, painful periods, and IBS.",
            sideEffects = "Very well tolerated. Rare allergic reactions.",
            foodNote = "Can be taken with or without food.",
            colorHex = "#00BCD4",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Aspégic",
            genericName = "Acide Acétylsalicylique",
            dosage = "100mg",
            category = "Antiplatelet / Analgesic",
            description = "Low-dose aspirin used to prevent blood clots, heart attacks, and strokes in at-risk patients.",
            sideEffects = "Stomach irritation, risk of bleeding. Avoid in under 16s for viral illness.",
            foodNote = "Take with food or after meals to protect the stomach.",
            colorHex = "#FF6B6B",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Vitamin D3",
            genericName = "Colécalciférol",
            dosage = "1000 UI",
            category = "Vitamin Supplement",
            description = "Supports bone health, immune function, and calcium absorption. Very common in Tunisia due to sun exposure habits.",
            sideEffects = "Generally safe. Overdose may cause nausea, weakness, or kidney stones.",
            foodNote = "Take with a fatty meal to improve absorption.",
            colorHex = "#FFC107",
            isPreloaded = true
        ),
        MedicationEntity(
            name = "Zyrtec",
            genericName = "Cétirizine",
            dosage = "10mg",
            category = "Antihistamine",
            description = "Relieves allergy symptoms: sneezing, runny nose, itchy eyes, and hives.",
            sideEffects = "May cause drowsiness, dry mouth, or headache.",
            foodNote = "Can be taken with or without food. Best taken in the evening.",
            colorHex = "#4CAF50",
            isPreloaded = true
        )
    )

    /**
     * Build interaction pairs using the inserted IDs.
     * Index corresponds to order in getMedications() list:
     * 0=Doliprane, 1=Ibuprofen, 2=Amoxicilline, 3=Augmentin,
     * 4=Inexium, 5=Glucophage, 6=Amlor, 7=Tahor,
     * 8=Spasfon, 9=Aspégic, 10=VitaminD3, 11=Zyrtec
     */
    fun getInteractions(ids: List<Long>): List<DrugInteractionEntity> {
        if (ids.size < 10) return emptyList()
        return listOf(
            // Ibuprofen + Aspégic (both NSAIDs → increased bleeding risk)
            DrugInteractionEntity(
                medicationId1 = ids[1],
                medicationId2 = ids[9],
                severity = InteractionSeverity.DANGER,
                description = "Taking Ibuprofen and Aspirin together significantly increases the risk of bleeding and stomach ulcers. Avoid combining NSAIDs."
            ),
            // Doliprane + Ibuprofen (both pain relievers → not recommended together)
            DrugInteractionEntity(
                medicationId1 = ids[0],
                medicationId2 = ids[1],
                severity = InteractionSeverity.WARNING,
                description = "Combining Doliprane (paracetamol) with Ibuprofen is generally safe short-term, but consult your doctor for prolonged use."
            ),
            // Amoxicilline + Augmentin (double antibiotic → redundant / toxic)
            DrugInteractionEntity(
                medicationId1 = ids[2],
                medicationId2 = ids[3],
                severity = InteractionSeverity.DANGER,
                description = "Do not take Amoxicilline and Augmentin together. Augmentin already contains Amoxicilline — double dosing can cause serious side effects."
            ),
            // Tahor + Amlor (combined cardiovascular effect → monitor closely)
            DrugInteractionEntity(
                medicationId1 = ids[7],
                medicationId2 = ids[6],
                severity = InteractionSeverity.WARNING,
                description = "Atorvastatine (Tahor) and Amlodipine (Amlor) are often prescribed together, but Amlodipine can slightly increase Atorvastatine blood levels. Monitor for muscle pain."
            ),
            // Glucophage + Aspégic (aspirin can lower blood sugar → hypoglycemia risk)
            DrugInteractionEntity(
                medicationId1 = ids[5],
                medicationId2 = ids[9],
                severity = InteractionSeverity.WARNING,
                description = "Aspirin may enhance the blood sugar–lowering effect of Metformine (Glucophage), potentially causing hypoglycemia. Monitor blood sugar closely."
            )
        )
    }
}
