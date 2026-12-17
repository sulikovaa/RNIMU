package dao.wpd;

import dto.WPDCriterias;

import java.util.List;

public interface WorkingProgramOfDisciplineDao {
    List<WPDCriterias> getWPDWithLimit(int limit);
    void insertIntoWPD(WPDCriterias wpdCriterias);
}
