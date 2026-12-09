<#import "/layout.ftlh" as l>
<@l.page title="Cook Sign Up">

  <section class="hero page-section tight">
    <div class="container">
      <h1>Create your account</h1>
      <p>Set up your provider account so we can get your catering profile in front of customers.</p>
    </div>
  </section>

  <section class="page-section">
    <div class="container">
      <div class="card form-card">

        <#-- US-5: account creation. The full profile is filled in right after on the profile page. -->
        <form method="post" action="/provider/register">

          <div class="form-group">
            <label for="firstName">First name</label>
            <input type="text" id="firstName" name="firstName" value="${form.firstName!}" placeholder="Jordan" />
            <#if errors.firstName??><small style="color:#b00020;">${errors.firstName}</small></#if>
          </div>

          <div class="form-group">
            <label for="lastName">Last name</label>
            <input type="text" id="lastName" name="lastName" value="${form.lastName!}" placeholder="Lee" />
            <#if errors.lastName??><small style="color:#b00020;">${errors.lastName}</small></#if>
          </div>

          <div class="form-group">
            <label for="businessName">Business name</label>
            <input type="text" id="businessName" name="businessName" value="${form.businessName!}" placeholder="Lee's Kitchen" />
            <#if errors.businessName??><small style="color:#b00020;">${errors.businessName}</small></#if>
          </div>

          <div class="form-group">
            <label for="email">Email</label>
            <input type="text" id="email" name="email" value="${form.email!}" placeholder="jordan@email.com" />
            <#if errors.email??><small style="color:#b00020;">${errors.email}</small></#if>
          </div>

          <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" placeholder="At least 8 characters" />
            <#if errors.password??><small style="color:#b00020;">${errors.password}</small></#if>
          </div>

          <div class="form-group">
            <label for="confirmPassword">Confirm password</label>
            <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Repeat your password" />
            <#if errors.confirmPassword??><small style="color:#b00020;">${errors.confirmPassword}</small></#if>
          </div>

          <@l.formErrors />

          <button type="submit" class="btn btn-primary btn-block">Create account</button>
        </form>

        <p class="form-footer-text">Already have an account? <a href="/provider/login">Log in</a></p>

      </div>
    </div>
  </section>

</@l.page>
