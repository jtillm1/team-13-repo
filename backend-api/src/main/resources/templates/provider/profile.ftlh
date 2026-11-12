<#import "/layout.ftlh" as l>
<@l.page title="Catering Profile" nav="provider">

  <#assign cuisineOptions = ["Italian", "Mexican", "American", "Asian", "Mediterranean"]>
  <#assign dietOptions = ["Vegetarian", "Vegan", "Gluten-Free", "Dairy-Free", "High-Protein"]>
  <#assign currentPrice = form.priceRange!"$$">

  <section class="page-section tight">
    <div class="container section-heading">
      <h1>Catering profile</h1>
      <p>This is what customers see when they browse cooks. Fill it out and save - you can come back and update it any time.</p>
    </div>
  </section>

  <section class="page-section tight">
    <div class="container grid grid-2">

      <#-- US-5: profile form, saved to the database -->
      <div class="card">
        <form method="post" action="/provider/profile">

          <div class="form-group">
            <label for="businessName">Business / cook name</label>
            <input type="text" id="businessName" name="businessName" value="${form.businessName!}" />
            <#if errors.businessName??><small style="color:#b00020;">${errors.businessName}</small></#if>
          </div>

          <div class="form-group">
            <label for="description">About / description</label>
            <textarea id="description" name="description" placeholder="Tell customers what makes your cooking special...">${form.description!}</textarea>
            <#if errors.description??><small style="color:#b00020;">${errors.description}</small></#if>
          </div>

          <div class="form-group">
            <label for="location">Location / delivery area</label>
            <input type="text" id="location" name="location" value="${form.location!}" placeholder="Charlotte, NC" />
          </div>

          <div class="form-group">
            <label for="phone">Contact phone</label>
            <input type="text" id="phone" name="phone" value="${form.phone!}" placeholder="(704) 555-0136" />
          </div>

          <div class="form-group">
            <label for="priceRange">Typical price range</label>
            <select id="priceRange" name="priceRange">
              <option value="$" <#if currentPrice == "$">selected</#if>>$ - Budget friendly</option>
              <option value="$$" <#if currentPrice == "$$">selected</#if>>$$ - Moderate</option>
              <option value="$$$" <#if currentPrice == "$$$">selected</#if>>$$$ - Premium</option>
            </select>
            <#if errors.priceRange??><small style="color:#b00020;">${errors.priceRange}</small></#if>
          </div>

          <div class="form-group">
            <label>Cuisine tags</label>
            <div class="checkbox-row">
              <#list cuisineOptions as option>
                <label class="checkbox-pill"><input type="checkbox" name="cuisineTags" value="${option}" <#if form.cuisineTags?seq_contains(option)>checked</#if> /> ${option}</label>
              </#list>
            </div>
          </div>

          <div class="form-group">
            <label>Dietary options offered</label>
            <div class="checkbox-row">
              <#list dietOptions as option>
                <label class="checkbox-pill"><input type="checkbox" name="dietaryTags" value="${option}" <#if form.dietaryTags?seq_contains(option)>checked</#if> /> ${option}</label>
              </#list>
            </div>
          </div>

          <#if saved??>
            <p style="color: var(--color-success-text);">Profile saved! Customers can now see this.</p>
          </#if>

          <@l.formErrors />

          <button type="submit" class="btn btn-primary btn-block">Save profile</button>
        </form>
      </div>

      <#-- How customers will see the saved profile -->
      <div>
        <p style="font-weight:600; margin-bottom:10px;">Preview - how customers will see you</p>
        <div class="card cook-card">
          <div class="cook-photo">${cook.name?trim?substring(0, 1)?upper_case}</div>
          <h3>${cook.name}</h3>
          <p style="color: var(--color-text-muted);"><#if cook.description?has_content>${cook.description}<#else>Your description will appear here.</#if></p>
          <p style="font-size:0.85rem; color: var(--color-text-muted);">${cook.location!}</p>
          <div class="tag-row">
            <#list cook.cuisineTags as tag><span class="tag">${tag}</span></#list>
          </div>
          <div class="tag-row">
            <#list cook.dietaryTags as tag><span class="tag">${tag}</span></#list>
          </div>
          <p><span class="rating"><#if cook.rating??>${ratingText}<#else>&#9733; New</#if></span></p>
        </div>
        <p style="font-size:0.85rem; color: var(--color-text-muted);">The preview updates when you save.</p>
      </div>

    </div>
  </section>

</@l.page>
