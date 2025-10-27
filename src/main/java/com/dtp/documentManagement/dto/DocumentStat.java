package com.dtp.documentManagement.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentStat {
    int numberDocument;
    int numberFolder;
    int numberPDFDocument; ////
    int numberTextDocument; ////
    int numberWordDocument;
    int numberExcelDocument; ////
    int numberPowerPointDocument; ///
    int numberImageDocument; ////
    int numberVideoDocument; ///
}
