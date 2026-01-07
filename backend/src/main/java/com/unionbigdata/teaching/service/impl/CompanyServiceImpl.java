package com.unionbigdata.teaching.service.impl;

import com.unionbigdata.teaching.entity.Company;
import com.unionbigdata.teaching.entity.SysUser;
import com.unionbigdata.teaching.mapper.CompanyMapper;
import com.unionbigdata.teaching.service.ICompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Service
public class CompanyServiceImpl implements ICompanyService {

    @Autowired
    private CompanyMapper companyMapper;

    @Override
    public void insertCompany(Company company) {
        companyMapper.insertCompany(company);
    }

    @Override
    public List<Company> selectAllCompany() {
        return companyMapper.selectAllCompany();
    }

    @Override
    public void deleteCompanyByID(long companyID) {
        companyMapper.deleteCompanyByID(companyID);
    }

    @Override
    public void updateCompany(Company company) {
        companyMapper.updateCompany(company);
    }

    @Override
    public void addUserToCompany(long userID, long companyID) {
        companyMapper.addUserToCompany(userID, companyID);
    }

    @Override
    public void removeUserFromCompany(long userID, long companyID) {
        companyMapper.removeUserFromCompany(userID, companyID);
    }

    @Override
    public List<SysUser> getCompanyUsers(long companyID) {
        return companyMapper.getCompanyUsers(companyID);
    }

    @Override
    public Company findCompanyByUserID(Long userID) {
        return companyMapper.findCompanyByUserID(userID);
    }

    @Override
    public Company findCompanyByUserName(String userName) {
        return companyMapper.findCompanyByUserName(userName);
    }

    @Transactional(readOnly = true)
    @Override
    public Company findCompanyByCompanyName(String companyName){
        return companyMapper.findCompanyByCompanyName(companyName);
    }

    @Override
    public Map<Long, String> selectAllCompanyIdName() {
        return companyMapper.selectAllCompanyIdName();
    }
}
