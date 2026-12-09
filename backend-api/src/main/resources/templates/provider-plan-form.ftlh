<#import "layout.ftlh" as layout>
<@layout.page title=pageTitle>

  <section class="hero page-section tight">
    <div class="container">
      <h1>${pageTitle}</h1>
      <p>Customers see the name, price, schedule and dietary options when they browse plans.</p>
    </div>
  </section>

  <section class="page-section">
    <div class="container">
      <div class="card form-card">

        <form method="post" action="${formAction}" novalidate>

          <div class="form-group">
            <label for="name">Plan name</label>
            <input type="text" id="name" name="name" value="${form.name!''}" placeholder="Weekly Family Dinners">
            <#if errors.name??><p class="field-error" style="color:#b00020;">${errors.name}</p></#if>
          </div>

          <div class="form-group">
            <label for="description">Description</label>
            <textarea id="description" name="description" placeholder="What is included in each delivery?">${form.description!''}</textarea>
            <#if errors.description??><p class="field-error" style="color:#b00020;">${errors.description}</p></#if>
          </div>

          <div class="form-group">
            <label for="price">Price per delivery ($)</label>
            <input type="text" id="price" name="price" value="${form.price!''}" placeholder="49.99">
            <#if errors.price??><p class="field-error" style="color:#b00020;">${errors.price}</p></#if>
          </div>

          <div class="form-group">
            <label for="frequency">How often it delivers</label>
            <select id="frequency" name="frequency">
              <#list frequencies as f>
                <option value="${f.value}" <#if (form.frequency!'') == f.value>selected</#if>>${f.label}</option>
              </#list>
            </select>
            <#if errors.frequency??><p class="field-error" style="color:#b00020;">${errors.frequency}</p></#if>
          </div>

          <div class="form-group">
            <label for="mealsPerDelivery">Meals per delivery</label>
            <input type="text" id="mealsPerDelivery" name="mealsPerDelivery" value="${form.mealsPerDelivery!''}" placeholder="5">
            <#if errors.mealsPerDelivery??><p class="field-error" style="color:#b00020;">${errors.mealsPerDelivery}</p></#if>
          </div>

          <div class="form-group">
            <label>Dietary options</label>
            <div class="checkbox-row">
              <#list diets as d>
                <label class="checkbox-pill">
                  <input type="checkbox" name="dietaryOptions" value="${d}"
                    <#if (form.dietaryOptions![])?seq_contains(d)>checked</#if>> ${d}
                </label>
              </#list>
            </div>
          </div>

          <button type="submit" class="btn btn-primary btn-block">${submitLabel}</button>
        </form>

        <p class="form-footer-text"><a href="/providers/${cookId?c}/plans">Back to my plans</a></p>

      </div>
    </div>
  </section>

</@layout.page>
