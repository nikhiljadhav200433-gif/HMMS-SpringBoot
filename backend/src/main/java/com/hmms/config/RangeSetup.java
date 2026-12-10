package com.hmms.config;

import com.hmms.model.Range;
import com.hmms.repository.RangeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * RangeSetup - Runs at startup.
 * Inserts the default health testing ranges (same as hmmsdb_springboot.sql)
 * when the table is empty, so a fresh database (e.g. on a hosting platform)
 * works without importing the SQL file by hand.
 */
@Component
public class RangeSetup implements CommandLineRunner {

    @Autowired private RangeRepository rangeRepo;

    @Override
    public void run(String... args) {
        if (rangeRepo.count() > 0) return;
        add("Blood Pressure",
            "<b><font color=\"#00cccc\">SYS/DIA</font></b><ul><li>90/60 or less - <b><font color=\"#ff0000\">Low BP</font></b></li><li>&gt;90/60 and &lt;120/80 - <b><font color=\"#66ff00\">Normal BP</font></b></li><li>&gt;120/80 and &lt;140/90 - <b><font color=\"#ff9900\">Little High BP</font></b></li><li>140/90 and above - <b><font color=\"#ff0000\">High BP</font></b></li></ul>");
        add("Blood Sugar",
            "<b><font color=\"#00cc99\">Fasting Blood Sugar</font></b><ul><li>70-100 mg/dl - <b><font color=\"#33cc00\">Normal</font></b></li><li>101-125 mg/dl - <font color=\"#ff9900\"><b>Prediabetes</b></font></li><li>125+ mg/dl - <font color=\"#ff3300\"><b>Diabetes</b></font></li></ul><b><font color=\"#00cc99\">Post Meal Blood Sugar</font></b><ul><li>70-140 mg/dl - <font color=\"#33cc00\"><b>Normal</b></font></li><li>141-200 mg/dl - <b><font color=\"#ff9900\">Prediabetes</font></b></li><li>200+ mg/dl - <b><font color=\"#ff3300\">Diabetes</font></b></li></ul>");
        add("Body Temperature",
            "<b>Body Temperature</b><ul><li>97°F - 98.6°F - <font color=\"#339900\"><b>Normal Temp</b></font></li><li>&gt; 98.6°F - <b><font color=\"#ff0000\">High Temp (Fever)</font></b></li><li>&lt; 97°F - <b><font color=\"#3399ff\">Low Temp (Hypothermia)</font></b></li></ul>");
        System.out.println("✅ Default health testing ranges created");
    }

    private void add(String testName, String description) {
        Range r = new Range();
        r.setTestName(testName);
        r.setDescription(description);
        rangeRepo.save(r);
    }
}
