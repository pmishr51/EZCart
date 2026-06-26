package com.ezcart.repository;

import com.ezcart.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ProductInventoryRepository extends JpaRepository<ProductInventory, Long> {
}
