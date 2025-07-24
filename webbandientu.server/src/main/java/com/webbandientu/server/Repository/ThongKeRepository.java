package com.webbandientu.server.Repository;


import com.webbandientu.server.Entity.DonHangEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThongKeRepository extends JpaRepository<DonHangEntity, String> {

}
