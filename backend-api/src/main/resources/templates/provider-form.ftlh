<#import "layout.ftlh" as layout>
<@layout.page title=editing?then("Cook Profile", "Cook Sign Up")>

  <section class="hero page-section tight">
    <div class="container">
      <h1>${editing?then("Your catering profile", "Create your cook account")}</h1>
      <p>${editing?then("This is what customers see when they browse cooks.", "Set up your account, then add your cuisine and dietary options.")}</p>
    </div>
  </section>

  <section class="page-section">
    <div class="container">
      <div class="card form-card">

        <form method="post" action="${formAction}" novalidate>

          <div class="form-group">
            <label for="name">Business / cook name</label>
            <input type="text" id="name" name="name" value="${cook.name!''}">
            <#if errors.name??><p class="field-error" style="color:#b00020;">${errors.name}</p></#if>
          </div>

          <#if editing>
            <div class="form-group">
              <label for="description">About / description</label>
              <textarea id="description" name="description" placeholder="Tell customers what makes your cooking special...">${cook.description!''}</textarea>
              <#if errors.description??><p class="field-error" style="color:#b00020;">${errors.description}</p></#if>
            </div>

            <div class="form-group">
              <label for="cuisine">Cuisine</label>
              <select id="cuisine" name="cuisine">
                <option value="">Choose a cuisine</option>
                <#list cuisines as c>
                  <option value="${c}" <#if (cook.cuisine!'') == c>selected</#if>>${c}</option>
                </#list>
              </select>
            </div>

            <div class="form-group">
              <label>Dietary options offered</label>
              <div class="checkbox-row">
                <#list diets as d>
                  <label class="checkbox-pill">
                    <input type="checkbox" name="dietaryOptions" value="${d}"
                      <#if (cook.dietaryOptions![])?seq_contains(d)>checked</#if>> ${d}
                  </label>
                </#list>
              </div>
            </div>

            <div class="form-group">
              <label for="imageUrl">Photo link (optional)</label>
              <input type="text" id="imageUrl" name="imageUrl" value="${cook.imageUrl!''}" placeholder="/images/my-photo.jpg">
              <#if errors.imageUrl??><p class="field-error" style="color:#b00020;">${errors.imageUrl}</p></#if>
            </div>

            <p style="color:var(--color-text-muted);">Email: ${cook.email!''}</p>
          <#else>
            <div class="form-group">
              <label for="email">Email</label>
              <input type="email" id="email" name="email" value="${cook.email!''}">
              <#if errors.email??><p class="field-error" style="color:#b00020;">${errors.email}</p></#if>
            </div>
          </#if>

          <div class="form-group">
            <label for="password"><#if editing>New password (leave blank to keep current)<#else>Password</#if></label>
            <input type="password" id="password" name="password">
            <#if errors.password??><p class="field-error" style="color:#b00020;">${errors.password}</p></#if>
          </div>

          <#if !editing>
            <div class="form-group">
              <label for="confirmPassword">Confirm password</label>
              <input type="password" id="confirmPassword" name="confirmPassword">
              <#if errors.confirmPassword??><p class="field-error" style="color:#b00020;">${errors.confirmPassword}</p></#if>
            </div>
          </#if>

          <button type="submit" class="btn btn-primary btn-block">${editing?then("Save Changes", "Create account")}</button>
        </form>

        <#if editing>
          <form method="post" action="/providers/${cookId?c}/delete" style="margin-top:12px;"
                onsubmit="return confirm('Delete your account? This cannot be undone.');">
            <button type="submit" class="btn btn-outline btn-block">Delete Account</button>
          </form>
        <#else>
          <p class="form-footer-text">Already have an account? <a href="/providers/login">Log in</a></p>
        </#if>

      </div>
    </div>
  </section>

</@layout.page>
