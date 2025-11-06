package com.businessoptions.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.businessoptions.entity.Product;
import com.businessoptions.entity.ProductSchemePremium;

public interface ProductSchmePremiumRepository extends JpaRepository<ProductSchemePremium, Integer> {

	@Query("select p.product from ProductSchemePremium p where p.product.id = :id ")
	Product findByProduct(@Param("id") Integer id);

	@Query("select p.premium from ProductSchemePremium p where p.product.id = :productId "
			+ "and p.scheme.id = :schemeId")
	BigDecimal findbyPremim(@Param("productId") Integer productId, @Param("schemeId") Integer schemeId);

	@Query("select p.premium "
		     + "from ProductSchemePremium p "
		     + "where p.product.id = :productId "
		     + "and p.scheme.id = :schemeId "
		     + "and :age >= p.fromAge "
		     + "and (:age <= p.toAge or p.toAge is null)")
	BigDecimal findPremiumByProductSchemeAndAge(@Param("productId") Integer productId,
			@Param("schemeId") Integer schemeId, @Param("age") Integer age);

}
