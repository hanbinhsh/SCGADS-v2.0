package com.unionbigdata.teaching.service;

import com.unionbigdata.teaching.entity.Company;
import com.unionbigdata.teaching.entity.SysUser;

import java.util.List;
import java.util.Map;

public interface ICompanyService {

    void insertCompany(Company company);
    List<Company> selectAllCompany();
    void deleteCompanyByID(long companyID);
    void updateCompany(Company company);
    void addUserToCompany(long userID, long companyID);
    void removeUserFromCompany(long userID, long companyID);
    List<SysUser> getCompanyUsers(long companyID);
    Company findCompanyByUserID(Long userID);
    Company findCompanyByUserName(String userName);
    public Company findCompanyByCompanyName(String companyName);
    Map<Long, String> selectAllCompanyIdName();
}
